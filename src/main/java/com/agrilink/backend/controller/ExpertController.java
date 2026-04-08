package com.agrilink.backend.controller;

import com.agrilink.backend.domain.ExpertSession;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.dto.PortalDtos.ExpertQueryAnswerRequest;
import com.agrilink.backend.dto.PortalDtos.ResourceRequest;
import com.agrilink.backend.dto.PortalDtos.SessionRequest;
import com.agrilink.backend.service.ExpertService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expert")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return expertService.dashboard();
    }

    @GetMapping("/content")
    public Map<String, Object> content() {
        return expertService.content();
    }

    @GetMapping("/guidance")
    public Map<String, Object> guidance() {
        return expertService.content();
    }

    @GetMapping("/queries")
    public Map<String, Object> queries() {
        return expertService.queries();
    }

    @GetMapping("/sessions")
    public Map<String, Object> sessions() {
        return expertService.sessions();
    }

    @PostMapping("/content")
    public LearningResource createContent(Principal principal, @Valid @RequestBody ResourceRequest request) {
        return expertService.createContent(principal.getName(), request);
    }

    @PostMapping("/sessions")
    public ExpertSession createSession(@Valid @RequestBody SessionRequest request) {
        return expertService.createSession(request);
    }

    @PutMapping("/queries/{queryId}/answer")
    public Object answerQuery(@PathVariable Long queryId, @Valid @RequestBody ExpertQueryAnswerRequest request) {
        return expertService.answerQuery(queryId, request);
    }
}
