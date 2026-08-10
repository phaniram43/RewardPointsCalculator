package com.rewards.points.handler;

import com.rewards.points.exception.RewardProcessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class RewardExceptionHandler {

    @ExceptionHandler(RewardProcessException.class)
    public ResponseEntity<Map<String, String>> handleRewardException(
            RewardProcessException ex) {

        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

}