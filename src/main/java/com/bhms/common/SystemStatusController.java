package com.bhms.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class SystemStatusController {

    @GetMapping
    public Map<String, String> getStatus() {
        return Map.of(
                "application", "Boarding House Management System",
                "status", "running"
        );
    }
}
