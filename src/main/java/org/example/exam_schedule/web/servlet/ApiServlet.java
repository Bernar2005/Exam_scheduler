package org.example.exam_schedule.web.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.example.exam_schedule.dao.*;
import org.example.exam_schedule.model.*;
import org.example.exam_schedule.util.PasswordUtil;
import org.example.exam_schedule.util.ApiSession;
import org.example.exam_schedule.util.ValidationUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/api/v1/*")
public class ApiServlet extends HttpServlet {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());
    private final UserDao users = new UserDao();
    private final SubjectDao subjects = new SubjectDao();
    private final TopicDao topics = new TopicDao();
    private final SessionDao sessions = new SessionDao();
    private final ProgressDao progress = new ProgressDao();

    @Override protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8"); resp.setCharacterEncoding("UTF-8"); resp.setContentType("application/json");
        String path=Optional.ofNullable(req.getPathInfo()).orElse("/"), method=req.getMethod();
        try {
            if(path.equals("/")&&method.equals("GET")){write(resp,200,map("name","Exam Schedule API","version","v1","csrfToken","/api/v1/auth/csrf","login","/api/v1/auth/login","subjects","/api/v1/subjects","topics","/api/v1/topics","sessions","/api/v1/sessions","progress","/api/v1/progress"));return;}
            if(path.equals("/auth/csrf")&&method.equals("GET")){ApiSession.State state=ApiSession.read(req);if(state==null)state=ApiSession.issue(req,resp,null);write(resp,200,Map.of("csrfToken",ApiSession.csrf(state)));return;}
            if(path.equals("/auth/register")){
                if(method.equals("POST")) register(req,resp);
                else method(resp,"POST");
                return;
            }
            if(path.equals("/auth/login")){
                if(method.equals("GET")){
                    resp.setHeader("Cache-Control","no-store");
                    resp.setStatus(HttpServletResponse.SC_SEE_OTHER);
                    resp.setHeader("Location",req.getContextPath()+"/login");
                }else if(method.equals("POST")){login(req,resp);}
                else{method(resp,"GET, POST");}
                return;
            }
            if(path.equals("/auth/logout")&&method.equals("POST")){ApiSession.clear(req,resp);resp.setStatus(204);return;}
            SessionUser u=currentUser(req);if(u==null){error(resp,401,"unauthorized","Log in to use this API.");return;}
            if(path.equals("/auth/me")&&method.equals("GET")){write(resp,200,map("userId",u.getUserId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole()));return;}
            if(path.equals("/subjects")||path.startsWith("/subjects/")){subject(req,resp,u,path,method);return;}
            if(path.equals("/topics")||path.startsWith("/topics/")){topic(req,resp,u,path,method);return;}
            if(path.equals("/sessions")||path.startsWith("/sessions/")){session(req,resp,u,path,method);return;}
            if(path.equals("/progress")&&method.equals("GET")){progress.refreshProgressForUser(u.getUserId());List<Map<String,Object>> a=new ArrayList<>();for(ProgressSummary x:progress.findByUserId(u.getUserId()))a.add(map("progressId",x.getProgressId(),"subjectId",x.getSubjectId(),"subjectName",x.getSubjectName(),"completionPercentage",x.getCompletionPercentage(),"totalSessions",x.getTotalSessions(),"completedSessions",x.getCompletedSessions()));write(resp,200,a);return;}
            error(resp,404,"not_found","API route not found.");
        } catch(com.fasterxml.jackson.core.JsonProcessingException e){error(resp,400,"invalid_request","Request body must contain valid JSON.");}
          catch(BadRequest e){error(resp,400,"invalid_request",e.getMessage());}
          catch(DateTimeParseException e){error(resp,400,"invalid_request","Date/time must use ISO format.");}
          catch(Exception e){LOG.log(Level.SEVERE,"API request failed",e);error(resp,500,"internal_error","The request could not be completed.");}
    }

    private void register(HttpServletRequest q,HttpServletResponse r)throws IOException{
        JsonNode b=body(q);
        String name=text(b,"name"), email=text(b,"email"), password=text(b,"password");
        if(name==null||name.trim().length()<2||name.trim().length()>120)
            throw new BadRequest("Name must be between 2 and 120 characters.");
        if(!ValidationUtil.isValidEmail(email)||email.trim().length()>190)
            throw new BadRequest("Provide a valid email address.");
        if(!ValidationUtil.isValidPassword(password)||password.length()>128)
            throw new BadRequest("Password must be 8 to 128 characters and include upper, lower and numeric characters.");
        email=email.trim().toLowerCase(Locale.ROOT);
        if(users.emailExists(email)){error(r,409,"email_exists","An account with this email already exists.");return;}
        User user=new User();
        user.setName(name.trim());user.setEmail(email);user.setPassword(PasswordUtil.hashPassword(password));user.setRole("student");
        int id;
        try { id=users.create(user); }
        catch(RuntimeException e){
            for(Throwable cause=e;cause!=null;cause=cause.getCause()){
                if(cause instanceof SQLException sql && "23505".equals(sql.getSQLState())){
                    error(r,409,"email_exists","An account with this email already exists.");return;
                }
            }
            throw e;
        }
        write(r,201,map("userId",id,"name",user.getName(),"email",email,"role","student"));
    }

    private void login(HttpServletRequest q,HttpServletResponse r)throws IOException{
        JsonNode b=body(q);String email=text(b,"email"),password=text(b,"password");if(email==null||password==null||email.isBlank()||password.isBlank())throw new BadRequest("email and password are required.");
        Optional<User> f=users.findByEmail(email.trim());if(f.isEmpty()||!PasswordUtil.verifyPassword(password,f.get().getPassword())){error(r,401,"invalid_credentials","Email or password is incorrect.");return;}
        User x=f.get();ApiSession.issue(q,r,new SessionUser(x.getUserId(),x.getName(),x.getEmail(),x.getRole()));
        write(r,200,map("userId",x.getUserId(),"name",x.getName(),"email",x.getEmail(),"role",x.getRole(),"message","Login successful. Fetch a new CSRF token before changing data."));
    }

    private void subject(HttpServletRequest q,HttpServletResponse r,SessionUser u,String p,String m)throws IOException{
        int id=id(p,"/subjects");
        if(m.equals("GET")){if(id==0){List<Map<String,Object>> a=new ArrayList<>();for(Subject x:subjects.findByUserId(u.getUserId()))a.add(map("subjectId",x.getSubjectId(),"subjectName",x.getSubjectName()));write(r,200,a);}else{Subject x=subjects.findByIdAndUserId(id,u.getUserId()).orElse(null);if(x==null){notFound(r);return;}write(r,200,map("subjectId",x.getSubjectId(),"subjectName",x.getSubjectName()));}return;}
        if(m.equals("POST")&&id==0){String n=requiredName(body(q),"subjectName");int key=subjects.create(new Subject(0,u.getUserId(),n));r.setHeader("Location",q.getRequestURI()+"/"+key);write(r,201,map("subjectId",key,"subjectName",n));return;}
        if(m.equals("PUT")&&id>0){String n=requiredName(body(q),"subjectName");if(!subjects.update(new Subject(id,u.getUserId(),n))){notFound(r);return;}write(r,200,map("subjectId",id,"subjectName",n));return;}
        if(m.equals("DELETE")&&id>0){if(!subjects.delete(id,u.getUserId()))notFound(r);else r.setStatus(204);return;}method(r,"GET, POST, PUT, DELETE");
    }

    private void topic(HttpServletRequest q,HttpServletResponse r,SessionUser u,String p,String m)throws IOException{
        int id=id(p,"/topics");
        if(m.equals("GET")){List<Map<String,Object>> a=new ArrayList<>();for(Topic x:topics.findByUserId(u.getUserId()))if(id==0||id==x.getTopicId())a.add(map("topicId",x.getTopicId(),"subjectId",x.getSubjectId(),"topicName",x.getTopicName(),"estimatedTime",x.getEstimatedTime(),"subjectName",x.getSubjectName()));if(id>0&&a.isEmpty()){notFound(r);return;}write(r,200,id==0?a:a.get(0));return;}
        if(m.equals("POST")&&id==0){JsonNode b=body(q);int sid=positive(b,"subjectId"),time=positive(b,"estimatedTime");String n=requiredName(b,"topicName");if(subjects.findByIdAndUserId(sid,u.getUserId()).isEmpty()){notFound(r);return;}int key=topics.create(new Topic(0,sid,n,time),u.getUserId());if(key==0){notFound(r);return;}r.setHeader("Location",q.getRequestURI()+"/"+key);write(r,201,map("topicId",key,"subjectId",sid,"topicName",n,"estimatedTime",time));return;}
        if(m.equals("PUT")&&id>0){JsonNode b=body(q);int sid=positive(b,"subjectId"),time=positive(b,"estimatedTime");String n=requiredName(b,"topicName");if(subjects.findByIdAndUserId(sid,u.getUserId()).isEmpty()){notFound(r);return;}if(!topics.update(new Topic(id,sid,n,time),u.getUserId())){notFound(r);return;}write(r,200,map("topicId",id,"subjectId",sid,"topicName",n,"estimatedTime",time));return;}
        if(m.equals("DELETE")&&id>0){if(!topics.delete(id,u.getUserId()))notFound(r);else r.setStatus(204);return;}method(r,"GET, POST, PUT, DELETE");
    }

    private void session(HttpServletRequest q,HttpServletResponse r,SessionUser u,String p,String m)throws IOException{
        int id=id(p,"/sessions");
        if(m.equals("GET")){if(id==0){List<Map<String,Object>> a=new ArrayList<>();for(StudySession x:sessions.findByUserId(u.getUserId()))a.add(sessionMap(x));write(r,200,a);}else{StudySession x=sessions.findByIdAndUserId(id,u.getUserId()).orElse(null);if(x==null){notFound(r);return;}write(r,200,sessionMap(x));}return;}
        if((m.equals("POST")&&id==0)||(m.equals("PUT")&&id>0)){JsonNode b=body(q);int tid=positive(b,"topicId"),dur=positive(b,"duration");String ds=text(b,"scheduledDate"),ts=text(b,"scheduledTime"),st=Optional.ofNullable(text(b,"status")).orElse("planned").toLowerCase(Locale.ROOT);if(ds==null||ts==null)throw new BadRequest("scheduledDate and scheduledTime are required.");if(!st.equals("planned")&&!st.equals("completed"))throw new BadRequest("status must be planned or completed.");if(topics.findByIdAndUserId(tid,u.getUserId()).isEmpty()){notFound(r);return;}StudySession x=new StudySession();x.setSessionId(id);x.setTopicId(tid);x.setScheduledDate(LocalDate.parse(ds));x.setScheduledTime(LocalTime.parse(ts));x.setDuration(dur);x.setStatus(st);if(id==0){int key=sessions.create(x,u.getUserId());if(key==0){notFound(r);return;}x.setSessionId(key);r.setHeader("Location",q.getRequestURI()+"/"+key);write(r,201,sessionMap(x));}else{if(!sessions.update(x,u.getUserId())){notFound(r);return;}write(r,200,sessionMap(x));}return;}
        if(m.equals("DELETE")&&id>0){if(!sessions.delete(id,u.getUserId()))notFound(r);else r.setStatus(204);return;}method(r,"GET, POST, PUT, DELETE");
    }

    private static Map<String,Object> sessionMap(StudySession x){return map("sessionId",x.getSessionId(),"topicId",x.getTopicId(),"topicName",x.getTopicName(),"subjectId",x.getSubjectId(),"subjectName",x.getSubjectName(),"scheduledDate",x.getScheduledDate()==null?null:x.getScheduledDate().toString(),"scheduledTime",x.getScheduledTime()==null?null:x.getScheduledTime().toString(),"duration",x.getDuration(),"status",x.getStatus());}
    private static SessionUser currentUser(HttpServletRequest q){ApiSession.State state=ApiSession.read(q);return state==null?null:state.user();}
    private static JsonNode body(HttpServletRequest q)throws IOException{String ct=q.getContentType();if(ct==null||!ct.toLowerCase(Locale.ROOT).startsWith("application/json"))throw new BadRequest("Send JSON with Content-Type: application/json.");JsonNode b=JSON.readTree(q.getInputStream());if(b==null||!b.isObject())throw new BadRequest("Request body must be a JSON object.");return b;}
    private static String text(JsonNode b,String k){JsonNode n=b.get(k);return n==null||n.isNull()?null:n.asText(null);}
    private static String requiredName(JsonNode b,String k){String s=text(b,k);if(s==null||s.trim().length()<2||s.trim().length()>100)throw new BadRequest(k+" must be between 2 and 100 characters.");return s.trim();}
    private static int positive(JsonNode b,String k){JsonNode n=b.get(k);if(n==null||!n.canConvertToInt()||n.asInt()<=0)throw new BadRequest(k+" must be a positive integer.");return n.asInt();}
    private static int id(String p,String base){if(p.equals(base))return 0;String s=p.substring(base.length()+1);try{int i=Integer.parseInt(s);if(i<1||s.contains("/"))throw new NumberFormatException();return i;}catch(Exception e){throw new BadRequest("Resource id must be a positive integer.");}}
    private static Map<String,Object> map(Object... p){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<p.length;i+=2)m.put((String)p[i],p[i+1]);return m;}
    private static void write(HttpServletResponse r,int code,Object value)throws IOException{r.setStatus(code);JSON.writeValue(r.getOutputStream(),value);}
    private static void error(HttpServletResponse r,int code,String tag,String message)throws IOException{write(r,code,Map.of("error",Map.of("code",tag,"message",message)));}
    private static void notFound(HttpServletResponse r)throws IOException{error(r,404,"not_found","Resource not found.");}
    private static void method(HttpServletResponse r,String allow)throws IOException{r.setHeader("Allow",allow);error(r,405,"method_not_allowed","HTTP method is not supported for this route.");}
    private static final class BadRequest extends RuntimeException{BadRequest(String m){super(m);}}
}
