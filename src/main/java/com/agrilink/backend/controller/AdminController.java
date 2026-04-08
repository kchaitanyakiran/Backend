package com.agrilink.backend.controller;

import com.agrilink.backend.domain.DiscussionTopic;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.dto.AuthDtos.AdminUserRequest;
import com.agrilink.backend.dto.AuthDtos.UserPayload;
import com.agrilink.backend.dto.PortalDtos.AdminDiscussionRequest;
import com.agrilink.backend.dto.PortalDtos.ResourceRequest;
import com.agrilink.backend.service.AdminService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        return adminService.overview();
    }

    @GetMapping("/users")
    public Map<String, Object> users(@RequestParam(required = false) String role) {
        return adminService.users(role);
    }

    @PostMapping("/users")
    public UserPayload createUser(@Valid @RequestBody AdminUserRequest request) {
        return adminService.createUser(request);
    }

    @PutMapping("/users/{userId}")
    public UserPayload updateUser(@PathVariable Long userId, @Valid @RequestBody AdminUserRequest request) {
        return adminService.updateUser(userId, request);
    }

    @DeleteMapping("/users/{userId}")
    public void deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
    }

    @GetMapping("/content")
    public Map<String, Object> content(@RequestParam(required = false) String status) {
        return adminService.content(status);
    }

    @GetMapping("/content/{contentId}")
    public LearningResource contentDetail(@PathVariable Long contentId) {
        return adminService.contentDetail(contentId);
    }

    @PostMapping("/content")
    public LearningResource createContent(Principal principal, @Valid @RequestBody ResourceRequest request) {
        return adminService.createContent(principal.getName(), request);
    }

    @PutMapping("/content/{contentId}")
    public LearningResource updateContent(@PathVariable Long contentId, @Valid @RequestBody ResourceRequest request) {
        return adminService.updateContent(contentId, request);
    }

    @DeleteMapping("/content/{contentId}")
    public void deleteContent(@PathVariable Long contentId) {
        adminService.deleteContent(contentId);
    }

    @GetMapping("/reports")
    public Map<String, Object> reports() {
        return adminService.reports();
    }

    @GetMapping("/reports/preview")
    public Map<String, Object> previewReport(@RequestParam(defaultValue = "users") String key) {
        return adminService.previewReport(key);
    }

    @GetMapping("/reports/export")
    public ResponseEntity<String> exportReport(@RequestParam(defaultValue = "users") String key) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "-report.csv\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(adminService.exportReport(key));
    }

    @GetMapping("/moderation")
    public Map<String, Object> moderation(@RequestParam(required = false) String filter) {
        return adminService.moderation(filter);
    }

    @PostMapping("/moderation")
    public DiscussionTopic createDiscussion(Principal principal, @Valid @RequestBody AdminDiscussionRequest request) {
        return adminService.createDiscussion(principal.getName(), request);
    }

    @GetMapping("/moderation/{discussionId}")
    public DiscussionTopic discussionDetail(@PathVariable Long discussionId) {
        return adminService.discussionDetail(discussionId);
    }

    @PutMapping("/moderation/{discussionId}")
    public DiscussionTopic updateDiscussion(@PathVariable Long discussionId, @Valid @RequestBody AdminDiscussionRequest request) {
        return adminService.updateDiscussion(discussionId, request);
    }

    @DeleteMapping("/moderation/{discussionId}")
    public void deleteDiscussion(@PathVariable Long discussionId) {
        adminService.deleteDiscussion(discussionId);
    }

    @GetMapping("/profile")
    public UserPayload profile(Principal principal) {
        return adminService.adminProfile(principal.getName());
    }
}
