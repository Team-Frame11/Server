package kr.hs.dgsw.itdaserver.global.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/** A non-simple header, combined with the CORS allowlist, protects cookie-authenticated POSTs. */
public class CookieRequestFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain chain) throws ServletException, IOException {
        String path = request.getServletPath();
        if (path.isEmpty()) {
            path = request.getRequestURI().substring(request.getContextPath().length());
        }
        if ("POST".equals(request.getMethod())
                && Set.of("/auth/refresh", "/auth/logout").contains(path)
                && !"XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"X-Requested-With 헤더가 필요합니다.\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
