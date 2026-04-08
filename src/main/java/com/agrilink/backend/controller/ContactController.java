package com.agrilink.backend.controller;

import com.agrilink.backend.dto.AuthDtos.ContactRequest;
import com.agrilink.backend.service.ContactService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping("/contact")
    public Map<String, Object> submit(@Valid @RequestBody ContactRequest request) {
        return contactService.submit(request);
    }
}
