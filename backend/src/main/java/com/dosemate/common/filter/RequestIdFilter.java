package com.dosemate.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that attaches a unique request ID to every HTTP request.
 *
 * <p>The ID is:
 * <ul>
 *   <li>Read from the {@code X-Request-Id} header if present (forwarded by a proxy).</li>
 *   <li>Otherwise generated as a random UUID.</li>
 * </ul>
 *
 * <p>The ID is stored in:
 * <ul>
 *   <li>{@code request} attribute as {@code "requestId"} — for use by exception handlers.</li>
 *   <li>SLF4J MDC as {@code "requestId"} — for structured log correlation.</li>
 *   <li>Response header {@code X-Request-Id} — for client-side correlation.</li>
 * </ul>
 */
@Component
@Order(1)
public class RequestIdFilter extends OncePerRequestFilter {

    private static final String HEADER_NAME = "X-Request-Id";
    private static final String MDC_KEY     = "requestId";
    private static final String ATTR_KEY    = "requestId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String requestId = request.getHeader(HEADER_NAME);
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }

        request.setAttribute(ATTR_KEY, requestId);
        response.setHeader(HEADER_NAME, requestId);
        MDC.put(MDC_KEY, requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
