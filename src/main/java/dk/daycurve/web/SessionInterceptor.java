package dk.daycurve.web;

import dk.daycurve.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

public class SessionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.ROLE) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        boolean reading = request.getMethod().equals("GET") || request.getMethod().equals("HEAD");
        boolean loggingOut = request.getRequestURI().equals(request.getContextPath() + "/logout");
        if (!reading && !loggingOut && session.getAttribute(SessionKeys.ROLE) != Role.EDITOR) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
