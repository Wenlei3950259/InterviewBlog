package com.gcode.blog.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<?>> handleIllegal(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(R.fail(400, e.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<R<?>> handleDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(R.fail(403, "无权访问"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<R<?>> handleAuth(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(R.fail(401, "认证失败"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<?>> handleAll(Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(500).body(R.fail(500, e.getMessage()));
    }
}
