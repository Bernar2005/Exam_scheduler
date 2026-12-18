package org.example.exam_schedule.web.session;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.*;
import org.example.exam_schedule.config.DatabaseConfig;
import org.example.exam_schedule.model.SessionUser;
import java.security.SecureRandom;
import java.sql.*;
import java.time.Instant;
import java.util.*;

final class DatabaseWebSession implements HttpSession {
    private static final String COOKIE="EXAM_WEB_SESSION";
    private static final ObjectMapper JSON=new ObjectMapper();
    private static final SecureRandom RANDOM=new SecureRandom();
    private static volatile boolean initialized;
    private final HttpServletRequest request;
    private final HttpServletResponse response;
    private final Runnable onInvalidate;
    private final Map<String,Object> attributes;
    private final String id;
    private final long created;
    private long accessed;
    private int timeout;
    private final boolean fresh;
    private boolean valid=true;

    private DatabaseWebSession(HttpServletRequest q,HttpServletResponse r,Runnable callback,
            String id,long created,long accessed,int timeout,Map<String,Object> attributes,boolean fresh) {
        request=q;response=r;onInvalidate=callback;this.id=id;this.created=created;
        this.accessed=accessed;this.timeout=timeout;this.attributes=attributes;this.fresh=fresh;
    }
    private static void initialize() {
        if(initialized)return;
        synchronized(DatabaseWebSession.class) {
            if(initialized)return;
            try(Connection c=DatabaseConfig.getConnection()) {
                c.setAutoCommit(false);
                try(Statement s=c.createStatement()) {
                    s.execute("SELECT pg_advisory_xact_lock(7143069821452)");
                    s.execute("CREATE TABLE IF NOT EXISTS web_sessions (session_id TEXT PRIMARY KEY, attributes TEXT NOT NULL, created_at BIGINT NOT NULL, accessed_at BIGINT NOT NULL, timeout_seconds INTEGER NOT NULL)");
                    s.execute("DELETE FROM web_sessions WHERE accessed_at + timeout_seconds < " + Instant.now().getEpochSecond());
                    c.commit();
                } catch(Exception e){c.rollback();throw e;}
                initialized=true;
            } catch(Exception e){throw new IllegalStateException("Could not initialize browser sessions.",e);}
        }
    }
    static DatabaseWebSession load(HttpServletRequest q,HttpServletResponse r,Runnable callback) {
        Cookie[] cookies=q.getCookies();
        if(cookies==null)return null;
        String id=null;
        for(Cookie cookie:cookies)if(COOKIE.equals(cookie.getName())){id=cookie.getValue();break;}
        if(id==null || !id.matches("[A-Za-z0-9_-]{43}"))return null;
        initialize();
        long now=Instant.now().getEpochSecond();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement s=c.prepareStatement(
                "SELECT attributes, created_at, timeout_seconds FROM web_sessions WHERE session_id = ? AND accessed_at + timeout_seconds >= ?")) {
            s.setString(1,id);s.setLong(2,now);
            try(ResultSet rs=s.executeQuery()) {
                if(!rs.next())return null;
                Map<String,Object> values=JSON.readValue(rs.getString(1),new TypeReference<Map<String,Object>>(){});
                Object raw=values.get("currentUser");
                if(raw instanceof Map<?,?> m)values.put("currentUser",new SessionUser(((Number)m.get("userId")).intValue(),
                        (String)m.get("name"),(String)m.get("email"),(String)m.get("role")));
                DatabaseWebSession session=new DatabaseWebSession(q,r,callback,id,rs.getLong(2),now,rs.getInt(3),values,false);
                try(PreparedStatement touch=c.prepareStatement("UPDATE web_sessions SET accessed_at = ? WHERE session_id = ?")) {
                    touch.setLong(1,now);touch.setString(2,id);
                    if(touch.executeUpdate()!=1)return null;
                }
                session.cookie(session.timeout);return session;
            }
        } catch(Exception e){throw new IllegalStateException("Could not read browser session.",e);}
    }
    static DatabaseWebSession create(HttpServletRequest q,HttpServletResponse r,Runnable callback) {
        initialize();
        byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);
        String id=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        long now=Instant.now().getEpochSecond();
        DatabaseWebSession session=new DatabaseWebSession(q,r,callback,id,now,now,1800,new HashMap<>(),true);
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement s=c.prepareStatement(
                "INSERT INTO web_sessions (session_id, attributes, created_at, accessed_at, timeout_seconds) VALUES (?, '{}', ?, ?, ?)")) {
            s.setString(1,id);s.setLong(2,now);s.setLong(3,now);s.setInt(4,1800);s.executeUpdate();
        } catch(Exception e){throw new IllegalStateException("Could not create browser session.",e);}
        session.cookie(1800);return session;
    }
    private void save() {
        check();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement s=c.prepareStatement(
                "UPDATE web_sessions SET attributes = ?, timeout_seconds = ? WHERE session_id = ?")) {
            s.setString(1,JSON.writeValueAsString(attributes));s.setInt(2,timeout);s.setString(3,id);
            if(s.executeUpdate()!=1)throw new IllegalStateException("Session expired.");
        } catch(Exception e){throw new IllegalStateException("Could not save browser session.",e);}
    }
    private void cookie(int age) {
        String path=request.getContextPath().isEmpty()?"/":request.getContextPath();
        boolean secure=request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        response.addHeader("Set-Cookie",COOKIE+"="+(age==0?"":id)+"; Path="+path+"; Max-Age="+age+
                "; HttpOnly; SameSite=Lax"+(secure?"; Secure":""));
        response.setHeader("Cache-Control","no-store");
    }
    private void check(){if(!valid)throw new IllegalStateException("Session is invalid.");}
    @Override public long getCreationTime(){check();return created*1000;}
    @Override public String getId(){return id;}
    @Override public long getLastAccessedTime(){check();return accessed*1000;}
    @Override public ServletContext getServletContext(){return request.getServletContext();}
    @Override public void setMaxInactiveInterval(int interval){check();timeout=interval>0?interval:1800;save();cookie(timeout);}
    @Override public int getMaxInactiveInterval(){check();return timeout;}
    @Override public Object getAttribute(String name){check();return attributes.get(name);}
    @Override public Enumeration<String> getAttributeNames(){check();return Collections.enumeration(new ArrayList<>(attributes.keySet()));}
    @Override public void setAttribute(String name,Object value){check();if(value==null){removeAttribute(name);return;}
        if(!(value instanceof String) && !(value instanceof SessionUser))throw new IllegalArgumentException("Unsupported session attribute.");
        attributes.put(name,value);save();}
    @Override public void removeAttribute(String name){check();attributes.remove(name);save();}
    @Override public void invalidate(){
        check();
        try(Connection c=DatabaseConfig.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM web_sessions WHERE session_id = ?")) {
            s.setString(1,id);s.executeUpdate();
        } catch(Exception e){throw new IllegalStateException("Could not invalidate browser session.",e);}
        valid=false;attributes.clear();cookie(0);onInvalidate.run();
    }
    @Override public boolean isNew(){check();return fresh;}
}
