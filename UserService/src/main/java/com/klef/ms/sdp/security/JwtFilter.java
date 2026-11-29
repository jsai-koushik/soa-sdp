
package com.klef.ms.sdp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.klef.ms.sdp.service.UserService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService service;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        System.out.println("\n========== JWT FILTER ==========");
        System.out.println("Request Path: " + path);
        System.out.println("Request Method: " + request.getMethod());

        // Public endpoints - no JWT required
        boolean isPublicEndpoint =
                path.equals("/user")
                || path.equals("/user/")
                || path.equals("/user/add")
                || path.equals("/user/login")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/actuator");

        if (isPublicEndpoint) {

            System.out.println("Public endpoint - JWT not required");

            chain.doFilter(request, response);
            return;
        }

        // Read Authorization header
        String header = request.getHeader("Authorization");

        System.out.println("Authorization Header: " + header);

        if (header == null || !header.startsWith("Bearer ")) {

            System.out.println("JWT token missing");

            sendErrorResponse(
                    response,
                    401,
                    "Authorization token is missing"
            );

            return;
        }

        String token = header.substring(7).trim();

        if (token.isEmpty()) {

            sendErrorResponse(
                    response,
                    401,
                    "JWT token is empty"
            );

            return;
        }

        try {

            // Extract username from token
            String username = jwtUtil.extractUsername(token);

            System.out.println("JWT Username: " + username);

            if (username == null || username.isEmpty()) {

                sendErrorResponse(
                        response,
                        401,
                        "Invalid JWT username"
                );

                return;
            }

            // Check whether authentication already exists
            if (SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                UserDetails userDetails =
                        service.loadUserByUsername(username);

                if (userDetails == null) {

                    sendErrorResponse(
                            response,
                            401,
                            "User not found"
                    );

                    return;
                }

                System.out.println(
                        "User Authorities: "
                        + userDetails.getAuthorities()
                );

                // Validate JWT token
                if (jwtUtil.validateToken(token, userDetails)) {

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authToken);

                    System.out.println("JWT validation successful");

                    System.out.println(
                            "Authenticated Authorities: "
                            + authToken.getAuthorities()
                    );

                } else {

                    System.out.println("JWT validation failed");

                    sendErrorResponse(
                            response,
                            401,
                            "Invalid or expired JWT token"
                    );

                    return;
                }
            }

        } catch (Exception e) {

            System.out.println("JWT Authentication Error: "
                    + e.getMessage());

            SecurityContextHolder.clearContext();

            sendErrorResponse(
                    response,
                    401,
                    "Invalid or expired JWT token"
            );

            return;
        }

        // Continue request
        chain.doFilter(request, response);
    }

    // Send JSON error response
    private void sendErrorResponse(
            HttpServletResponse response,
            int status,
            String message)
            throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String jsonResponse =
                "{\"error\":\"Unauthorized\",\"message\":\""
                + message
                + "\"}";

        response.getWriter().write(jsonResponse);
    }
}
