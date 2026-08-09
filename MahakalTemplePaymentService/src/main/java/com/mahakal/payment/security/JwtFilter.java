package com.mahakal.payment.security;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired private JwtValidator jwtValidator;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        // /internal/** is machine-to-machine traffic authenticated by InternalApiKeyFilter
        // (X-Internal-Api-Key header), not by end-user JWTs. Without this check, every
        // call from the main app's PaymentServiceClient (e.g. revenue-stats) gets rejected
        // here with 401 before it ever reaches InternalApiKeyFilter or the controller,
        // since both filters are plain @Component servlet filters registered for all paths
        // with no security-chain ordering (spring-boot-starter-security is disabled here).
        if (request.getRequestURI().startsWith("/internal/")) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtValidator.validateAndExtract(header.substring(7));
                CurrentUser user = new CurrentUser();
                user.setEmail(claims.getSubject());
                user.setRole(claims.get("role", String.class));
                request.setAttribute("currentUser", user);
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                return;
            }
        } else {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing token");
            return;
        }
        chain.doFilter(request, response);
    }
}