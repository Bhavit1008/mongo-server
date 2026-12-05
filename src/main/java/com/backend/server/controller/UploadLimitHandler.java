package com.backend.server.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * A file over spring.servlet.multipart.max-file-size is rejected while the
 * request is being parsed, before any controller (and its @CrossOrigin) runs.
 * Without this the browser got a 500 with no CORS header — which looks like a
 * dead connection — instead of a clear "too large" answer.
 */
@ControllerAdvice
public class UploadLimitHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> tooLarge(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .header("Access-Control-Allow-Origin", "*")
                .body("the photo is too large. Try a smaller photo.");
    }
}
