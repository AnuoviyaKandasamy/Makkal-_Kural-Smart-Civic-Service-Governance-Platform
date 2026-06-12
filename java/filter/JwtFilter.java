package filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.JwtUtil;
import java.io.IOException;

@WebFilter("/*")
public class JwtFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI();
        String contextPath = req.getContextPath();

        // 1. PUBLIC PATH HANDLING
        if (isPublicPath(path, contextPath)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. AUTHENTICATION (JWT)
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"message\":\"Authentication Required\"}");
            return;
        }

        try {
            String token = authHeader.substring(7);
            Claims claims = JwtUtil.validateToken(token);
            req.setAttribute("role", claims.get("role", String.class));
            req.setAttribute("userId", claims.get("userId", Integer.class));
            req.setAttribute("email", claims.getSubject());
            
            // Extract name if available, else default
            Object nameClaim = claims.get("name");
            req.setAttribute("name", nameClaim != null ? nameClaim.toString() : "Citizen");

            chain.doFilter(request, response);
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\":\"Invalid or expired session\"}");
        }
    }

    private boolean isPublicPath(String path, String contextPath) {
        String relativePath = path.substring(contextPath.length());
        
        // Root access
        if (relativePath.equals("/") || relativePath.isEmpty() || relativePath.equals("/index.html")) {
            return true;
        }

        // Standard Public Endpoints
        return relativePath.contains("/css/") || 
               relativePath.contains("/js/") || 
               relativePath.contains("/images/") || 
               relativePath.contains("/uploads/") || 
               relativePath.equals("/login") || 
               relativePath.equals("/register") || 
               relativePath.equals("/forgot-password") ||
               relativePath.equals("/complaint/track") || 
               relativePath.equals("/start") ||
               relativePath.endsWith(".html");
    }
}