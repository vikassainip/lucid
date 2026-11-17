package com.lucid.core.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class WebSocketAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketAuthenticationFilter.class);

    private final JwtService jwtService;

    public WebSocketAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String upgradeHeader = request.getHeader("Upgrade");
        String requestUri = request.getRequestURI();
        return !"websocket".equalsIgnoreCase(upgradeHeader)
                && (requestUri == null || !requestUri.contains("/websocket/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        logger.info("Incoming WebSocket request for WebSocketJwtAuthenticator: {} {}", request.getMethod(), request.getRequestURI());
        String token = jwtService.resolveTokenFromWebSocketRequest(request);

        if (token == null || !jwtService.isTokenValid(token)) {
            logger.error("Unauthorized websocket request. Token is missing or invalid.");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized websocket request");
            return;
        }

        String username = jwtService.extractUsername(token);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                Collections.emptyList()
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        logger.info("WebSocket request authenticated for user: {}", username);
        filterChain.doFilter(request, response);
    }
}
