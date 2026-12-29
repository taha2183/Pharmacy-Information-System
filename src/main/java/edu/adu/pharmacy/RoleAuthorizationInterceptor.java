package edu.adu.pharmacy;

import jakarta.servlet.http.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.*;

@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {
    private final AuthService auth;
    public RoleAuthorizationInterceptor(AuthService auth) { this.auth=auth; }
    @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;
        String path=req.getRequestURI();
        if (!path.startsWith("/api/") || path.equals("/api/login") || path.equals("/api/health")) return true;
        AuthService.User user=auth.user(req.getHeader("X-Auth-Token"));
        if (user==null) { reject(res,401,"Please log in to continue."); return false; }
        String method=req.getMethod(); String role=user.role(); boolean allowed;
        if (path.equals("/api/employees") || path.startsWith("/api/employees/")) allowed="ADMIN".equals(role);
        else if (path.equals("/api/medicines") || path.startsWith("/api/medicines/"))
            allowed="GET".equals(method) || Set.of("ADMIN","PHARMACIST").contains(role);
        else if (path.equals("/api/suppliers") || path.equals("/api/batches") || path.startsWith("/api/batches/"))
            allowed=Set.of("ADMIN","PHARMACIST").contains(role);
        else if (path.equals("/api/purchases")) allowed=Set.of("ADMIN","PHARMACIST").contains(role);
        else if (path.equals("/api/sales")) allowed=Set.of("ADMIN","PHARMACIST","CASHIER").contains(role);
        else if (path.startsWith("/api/reports/"))
    allowed=Set.of("ADMIN","PHARMACIST").contains(role);
        else if (path.equals("/api/dashboard")) allowed=true;
        else allowed=false;
        if (!allowed) { reject(res,403,"Your role does not have permission to perform this action."); return false; }
        req.setAttribute("authenticatedUser",user);
        return true;
    }
    private void reject(HttpServletResponse res,int status,String message) throws Exception {
        res.setStatus(status); res.setContentType(MediaType.APPLICATION_JSON_VALUE); res.getWriter().write("{\"error\":\""+message+"\"}");
    }
}
