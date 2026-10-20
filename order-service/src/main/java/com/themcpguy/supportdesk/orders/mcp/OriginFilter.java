package com.themcpguy.supportdesk.orders.mcp;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Validates the Origin header on the MCP endpoint, as the Streamable HTTP transport requires.
 *
 * <p>A browser sends Origin on every cross-site request, so a page from any other site that
 * posts to /mcp is answered with 403 before the request reaches the MCP server. Non-browser
 * clients such as curl and support-agent do not send an Origin header and are let through.
 */
@Component
public class OriginFilter extends OncePerRequestFilter {

    static final Set<String> ALLOWED_ORIGINS = Set.of(
            "http://localhost:5173",   // the React frontend
            "http://localhost:8080");  // this service's own pages, such as the H2 console

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/mcp");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin != null && !ALLOWED_ORIGINS.contains(origin)) {
            response.sendError(HttpStatus.FORBIDDEN.value());
            return;
        }
        chain.doFilter(request, response);
    }
}
