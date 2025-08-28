package com.pvt.authentication;

import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {
    private final String apiKeyHeader = "X-API-Key"; // api header
    private final String validApiKey = "8292EB40F91DCF46950913B1ECC1AB22ED3F7C7491186059D7FAF71D161D791F"; // api-nyckel
    private final String excludedUrlPattern = "/app/donate"; // URL att exkludera från filter
    private final String excludedUrl = "/app/swish/callback"; // URL att exkludera från filter

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull jakarta.servlet.http.HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();

        // hantera cross origin
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "X-API-Key, Content-Type");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // Check if the request URI starts with the excluded URL
        if (requestURI.startsWith(excludedUrlPattern)) {
            filterChain.doFilter(request, response); // Allow the request to proceed without authentication
            return;
        }

        // Check if the request URI starts with the excluded URL
        if (requestURI.startsWith(excludedUrl)) {
            filterChain.doFilter(request, response); // Allow the request to proceed without authentication
            return;
        }

        // Perform API key authentication for other requests
        String providedApiKey = request.getHeader(apiKeyHeader);
        if (providedApiKey != null && providedApiKey.equals(validApiKey)) {
            filterChain.doFilter(request, response); // Proceed with the request
        } else {
            response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "X-API-Key, Content-Type");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid API key"); // Customize the error message
        }
    }
}
