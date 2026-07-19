package com.ecommerce.ecommcart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ecommerce.ecommcart.lib.LoggerWrapper;

import java.util.Map;



@RestController
public class HealthController {

    @GetMapping("/testhealth")
    public ResponseEntity<Map<String, String>> testHealth() {
        LoggerWrapper.infoLog("/testhealth - Server is healthy and responsive !");
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(Map.of("message", "This server is healthy"));
    }
}
