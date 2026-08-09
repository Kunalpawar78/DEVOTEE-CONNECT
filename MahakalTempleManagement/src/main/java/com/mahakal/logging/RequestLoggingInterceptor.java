package com.mahakal.logging;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.mahakal.security.CustomUserDetails;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final String START_TIME_ATTR = "requestStartTime";

    private final LogForwarderClient logForwarder;

    public RequestLoggingInterceptor(LogForwarderClient logForwarder) {
        this.logForwarder = logForwarder;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, Exception ex) {
        long startTime = (long) request.getAttribute(START_TIME_ATTR);
        long duration = System.currentTimeMillis() - startTime;
        int status = response.getStatus();

        String level = status >= 500 ? "ERROR" : status >= 400 ? "WARN" : "INFO";
        String userEmail = getCurrentUserEmail();
        String message = ex != null ? "Unhandled exception: " + ex.getMessage() : "Request completed";

        logForwarder.sendApiLog(level, request.getMethod(), request.getRequestURI(), status, duration, userEmail, message);
    }

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUsername();
        }
        return null; // unauthenticated request (e.g. login, register, forgot-password)
    }
}