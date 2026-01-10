package com.turf.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/turf")
@CrossOrigin(origins = "*")
public class HealthCheckController {

    @RequestMapping(value = "/health", method = RequestMethod.HEAD)
    public ResponseEntity<Void> healthCheck() {
        System.out.println("---------- HEALTH CHECK ----------");
        return ResponseEntity.ok().build();
    }
}

