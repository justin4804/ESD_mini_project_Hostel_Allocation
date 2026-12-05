package com.esd.hostel.security;

import com.esd.hostel.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/** 401 / 403 raised by the security filter chain, returned as the same JSON shape as GlobalExceptionHandler. */
@Component
@RequiredArgsConstructor
public class RestSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override   // not logged in -> 401 (never a redirect to Google for API calls)
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        write(req, res, HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Please sign in to continue.");
    }

    @Override   // logged in but wrong role (or bad CSRF token) -> 403
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex) throws IOException {
        if (ex instanceof CsrfException) {
            write(req, res, HttpStatus.FORBIDDEN, "CSRF_TOKEN_INVALID",
                    "Security token missing or expired. Refresh the page and try again.");
        } else {
            write(req, res, HttpStatus.FORBIDDEN, "ACCESS_DENIED", "You do not have permission to perform this action.");
        }
    }

    private void write(HttpServletRequest req, HttpServletResponse res, HttpStatus status,
                       String code, String message) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getOutputStream(),
                new ErrorResponse(Instant.now(), status.value(), code, message, req.getRequestURI(), null));
    }
}
