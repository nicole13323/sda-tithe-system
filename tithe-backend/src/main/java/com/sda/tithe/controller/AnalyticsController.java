package com.sda.tithe.controller;

import com.sda.tithe.security.AuthUser;
import com.sda.tithe.service.AnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService service;
    public AnalyticsController(AnalyticsService service) { this.service = service; }

    @GetMapping("/church")
    public Map<String, Object> church(@AuthenticationPrincipal AuthUser u) { return service.church(u.id()); }

    @GetMapping("/manager")
    public Map<String, Object> manager() { return service.manager(); }
}
