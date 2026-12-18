package org.example.exam_schedule.web.session;

import jakarta.servlet.*;
import org.example.exam_schedule.web.filter.BrowserRoutes;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Install before the CSRF and authentication filters. */
public class DatabaseWebSessionFilter implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletRequest q=(HttpServletRequest)request;
        HttpServletResponse r=(HttpServletResponse)response;
        String path=q.getRequestURI().substring(q.getContextPath().length());
        if(!BrowserRoutes.isPage(path) && ("GET".equals(q.getMethod()) || "HEAD".equals(q.getMethod())) || path.startsWith("/api/") || path.startsWith("/assets/")) {
            chain.doFilter(request,response);return;
        }
        chain.doFilter(new WebRequest(q,r),response);
    }
    private static final class WebRequest extends HttpServletRequestWrapper {
        private final HttpServletResponse response;
        private DatabaseWebSession session;
        private boolean loaded;
        WebRequest(HttpServletRequest request,HttpServletResponse response){super(request);this.response=response;}
        private void load(){
            if(!loaded){loaded=true;session=DatabaseWebSession.load((HttpServletRequest)getRequest(),response,()->session=null);}
        }
        @Override public HttpSession getSession(boolean create){
            load();
            if(session==null && create)session=DatabaseWebSession.create((HttpServletRequest)getRequest(),response,()->session=null);
            return session;
        }
        @Override public HttpSession getSession(){return getSession(true);}
    }
}
