package com.turf.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/v1/turf")
@CrossOrigin("https://dashboard.uptimerobot.com")
public class HealthCheckController {
    private static final Logger logger = LoggerFactory.getLogger(HealthCheckController.class);

    @RequestMapping(value = "/health", method = {RequestMethod.HEAD, RequestMethod.GET})
    public ResponseEntity<Void> healthCheck() {

        logger.info("---------- HEALTH CHECK ----------");
        return ResponseEntity.ok().build();
    }
}

