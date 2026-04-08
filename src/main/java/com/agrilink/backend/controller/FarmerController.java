package com.agrilink.backend.controller;

import com.agrilink.backend.service.FarmerService;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/farmer")
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Principal principal) {
        return farmerService.dashboard(principal.getName());
    }

    @GetMapping("/opportunities")
    public Map<String, Object> opportunities(@RequestParam(required = false) String search) {
        return farmerService.opportunities(search);
    }

    @GetMapping("/connections")
    public Map<String, Object> connections(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category
    ) {
        return farmerService.connections(search, category);
    }

    @GetMapping("/initiatives")
    public Map<String, Object> initiatives(@RequestParam(required = false) String search) {
        return farmerService.initiatives(search);
    }

    @GetMapping("/resources")
    public Map<String, Object> resources(@RequestParam(required = false) String search) {
        return farmerService.resources(search);
    }
}
