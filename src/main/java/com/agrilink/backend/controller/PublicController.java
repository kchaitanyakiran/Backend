package com.agrilink.backend.controller;

import com.agrilink.backend.domain.DiscussionTopic;
import com.agrilink.backend.dto.PortalDtos.DiscussionRequest;
import com.agrilink.backend.service.PublicPortalService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final PublicPortalService publicPortalService;

    @GetMapping("/explore")
    public Map<String, Object> explore() {
        return publicPortalService.explore();
    }

    @GetMapping("/discussions")
    public Map<String, Object> discussions() {
        return publicPortalService.discussions();
    }

    @GetMapping("/learn")
    public Map<String, Object> learn() {
        return publicPortalService.learn();
    }

    @GetMapping("/support")
    public Map<String, Object> support() {
        return publicPortalService.support();
    }

    @GetMapping("/impact")
    public Map<String, Object> impact() {
        return publicPortalService.impact();
    }

    @PostMapping("/discussions")
    public DiscussionTopic createDiscussion(@Valid @RequestBody DiscussionRequest request) {
        return publicPortalService.createDiscussion(request);
    }
}
