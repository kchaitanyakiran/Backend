package com.agrilink.backend.service;

import com.agrilink.backend.domain.ContactMessage;
import com.agrilink.backend.domain.DiscussionTopic;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.domain.Role;
import com.agrilink.backend.domain.UserAccount;
import com.agrilink.backend.dto.AuthDtos.AdminUserRequest;
import com.agrilink.backend.dto.AuthDtos.UserPayload;
import com.agrilink.backend.dto.PortalDtos.AdminDiscussionRequest;
import com.agrilink.backend.dto.PortalDtos.ResourceRequest;
import com.agrilink.backend.exception.ApiException;
import com.agrilink.backend.repository.ContactMessageRepository;
import com.agrilink.backend.repository.DiscussionTopicRepository;
import com.agrilink.backend.repository.ExpertQueryRepository;
import com.agrilink.backend.repository.LearningResourceRepository;
import com.agrilink.backend.repository.UserAccountRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final LearningResourceRepository learningResourceRepository;
    private final DiscussionTopicRepository discussionTopicRepository;
    private final ExpertQueryRepository expertQueryRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> overview() {
        long platformActivity = learningResourceRepository.count()
                + discussionTopicRepository.count()
                + expertQueryRepository.count()
                + contactMessageRepository.count();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("stats", List.of(
                Map.of("label", "Total Users", "value", userAccountRepository.count(), "change", monthlyChange(userAccountRepository.count()), "color", "#1B5E20"),
                Map.of("label", "Content Posts", "value", learningResourceRepository.count(), "change", monthlyChange(learningResourceRepository.count()), "color", "#2E7D32"),
                Map.of("label", "Active Discussions", "value", discussionTopicRepository.countByStatusIgnoreCase("ACTIVE"), "change", monthlyChange(discussionTopicRepository.count()), "color", "#43A047"),
                Map.of("label", "Platform Activity", "value", platformActivity, "change", monthlyChange(platformActivity), "color", "#C9A961")
        ));
        response.put("growth", buildGrowthSeries());
        response.put("contentActivity", buildContentActivitySeries());
        response.put("recentActivity", buildRecentActivity());
        response.put("quickActions", List.of(
                Map.of("label", "Review Content", "path", "/admin/content"),
                Map.of("label", "Manage Users", "path", "/admin/users"),
                Map.of("label", "Check Moderation", "path", "/admin/moderation")
        ));
        return response;
    }

    public Map<String, Object> users(String role) {
        List<UserAccount> users = role == null || role.isBlank() || "TOTAL_USERS".equalsIgnoreCase(role)
                ? userAccountRepository.findAll()
                : userAccountRepository.findByRole(Role.valueOf(role.toUpperCase()));

        return Map.of(
                "stats", List.of(
                        Map.of("label", "Total Users", "value", userAccountRepository.count(), "roleFilter", "TOTAL_USERS", "color", "#1B5E20"),
                        Map.of("label", "Farmers", "value", userAccountRepository.countByRole(Role.FARMER), "roleFilter", "FARMER", "color", "#2E7D32"),
                        Map.of("label", "Experts", "value", userAccountRepository.countByRole(Role.EXPERT), "roleFilter", "EXPERT", "color", "#43A047"),
                        Map.of("label", "Public", "value", userAccountRepository.countByRole(Role.PUBLIC), "roleFilter", "PUBLIC", "color", "#C9A961")
                ),
                "items", users.stream()
                        .sorted(Comparator.comparing(UserAccount::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                        .map(this::toUserMap)
                        .toList()
        );
    }

    public UserPayload createUser(AdminUserRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new ApiException("Password is required when creating a user.");
        }
        userAccountRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new ApiException("A user with this email already exists.");
        });

        UserAccount user = UserAccount.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .phone(request.phone().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role() == null ? Role.PUBLIC : request.role())
                .location(blankToNull(request.location()))
                .bio(blankToNull(request.bio()))
                .build();

        return toPayload(userAccountRepository.save(user));
    }

    public UserPayload updateUser(Long userId, AdminUserRequest request) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found."));
        userAccountRepository.findByEmailIgnoreCase(request.email())
                .filter(existing -> !existing.getId().equals(userId))
                .ifPresent(existing -> {
                    throw new ApiException("Another user already uses this email.");
                });

        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(request.phone().trim());
        user.setRole(request.role() == null ? user.getRole() : request.role());
        user.setLocation(blankToNull(request.location()));
        user.setBio(blankToNull(request.bio()));
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        return toPayload(userAccountRepository.save(user));
    }

    public void deleteUser(Long userId) {
        userAccountRepository.deleteById(userId);
    }

    public Map<String, Object> reports() {
        return Map.of(
                "reports", List.of(
                        Map.of("title", "User Activity Report", "key", "users", "status", userAccountRepository.count() + " users"),
                        Map.of("title", "Content Performance", "key", "content", "status", learningResourceRepository.count() + " posts"),
                        Map.of("title", "Discussion Moderation", "key", "moderation", "status", discussionTopicRepository.count() + " discussions"),
                        Map.of("title", "Support Inbox", "key", "support", "status", contactMessageRepository.count() + " contact messages")
                )
        );
    }

    public Map<String, Object> previewReport(String reportKey) {
        String key = reportKey == null ? "users" : reportKey.toLowerCase();
        return switch (key) {
            case "content" -> buildContentPreview();
            case "moderation" -> buildModerationPreview();
            case "support" -> buildSupportPreview();
            default -> buildUsersPreview();
        };
    }

    public String exportReport(String reportKey) {
        String key = reportKey == null ? "users" : reportKey.toLowerCase();
        return switch (key) {
            case "content" -> exportContentCsv();
            case "moderation" -> exportModerationCsv();
            case "support" -> exportSupportCsv();
            default -> exportUsersCsv();
        };
    }

    public Map<String, Object> moderation(String filter) {
        List<DiscussionTopic> items = filter == null || filter.isBlank()
                ? discussionTopicRepository.findAll()
                : switch (filter.toUpperCase()) {
                    case "PENDING_REVIEWS" -> discussionTopicRepository.findByStatusIgnoreCase("PENDING_REVIEW");
                    case "FLAGGED_POSTS" -> discussionTopicRepository.findByStatusIgnoreCase("FLAGGED");
                    case "OPEN_QUERIES" -> discussionTopicRepository.findByStatusIgnoreCase("ACTIVE");
                    default -> discussionTopicRepository.findAll();
                };

        return Map.of(
                "stats", List.of(
                        Map.of("label", "Pending Reviews", "value", discussionTopicRepository.countByStatusIgnoreCase("PENDING_REVIEW"), "filterKey", "PENDING_REVIEWS"),
                        Map.of("label", "Flagged Posts", "value", discussionTopicRepository.countByStatusIgnoreCase("FLAGGED"), "filterKey", "FLAGGED_POSTS"),
                        Map.of("label", "Open Queries", "value", discussionTopicRepository.countByStatusIgnoreCase("ACTIVE"), "filterKey", "OPEN_QUERIES")
                ),
                "items", items.stream()
                        .sorted(Comparator.comparing(DiscussionTopic::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                        .toList()
        );
    }

    public DiscussionTopic discussionDetail(Long discussionId) {
        return discussionTopicRepository.findById(discussionId)
                .orElseThrow(() -> new ApiException("Discussion not found."));
    }

    public DiscussionTopic createDiscussion(String adminEmail, AdminDiscussionRequest request) {
        UserAccount admin = authService.getByEmail(adminEmail);
        DiscussionTopic discussion = mapDiscussion(null, request, admin.getFullName());
        return discussionTopicRepository.save(discussion);
    }

    public DiscussionTopic updateDiscussion(Long discussionId, AdminDiscussionRequest request) {
        DiscussionTopic existing = discussionTopicRepository.findById(discussionId)
                .orElseThrow(() -> new ApiException("Discussion not found."));
        DiscussionTopic updated = mapDiscussion(existing, request, existing.getAuthorName());
        return discussionTopicRepository.save(updated);
    }

    public void deleteDiscussion(Long discussionId) {
        discussionTopicRepository.deleteById(discussionId);
    }

    public Map<String, Object> content(String status) {
        List<LearningResource> items = status == null || status.isBlank()
                ? learningResourceRepository.findAll()
                : learningResourceRepository.findByStatusIgnoreCase(status);

        return Map.of(
                "stats", List.of(
                        Map.of("label", "Published", "value", learningResourceRepository.countByStatusIgnoreCase("PUBLISHED"), "statusKey", "PUBLISHED", "color", "#1B5E20"),
                        Map.of("label", "Draft", "value", learningResourceRepository.countByStatusIgnoreCase("DRAFT"), "statusKey", "DRAFT", "color", "#2E7D32"),
                        Map.of("label", "Pending Review", "value", learningResourceRepository.countByStatusIgnoreCase("PENDING_REVIEW"), "statusKey", "PENDING_REVIEW", "color", "#C9A961"),
                        Map.of("label", "Archived", "value", learningResourceRepository.countByStatusIgnoreCase("ARCHIVED"), "statusKey", "ARCHIVED", "color", "#5D4037")
                ),
                "items", items.stream()
                        .sorted(Comparator.comparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                        .toList()
        );
    }

    public LearningResource createContent(String adminEmail, ResourceRequest request) {
        UserAccount admin = authService.getByEmail(adminEmail);
        LearningResource resource = mapResource(null, request, admin.getFullName());
        return learningResourceRepository.save(resource);
    }

    public LearningResource updateContent(Long contentId, ResourceRequest request) {
        LearningResource existing = learningResourceRepository.findById(contentId)
                .orElseThrow(() -> new ApiException("Content not found."));
        LearningResource resource = mapResource(existing, request, existing.getAuthorName());
        return learningResourceRepository.save(resource);
    }

    public void deleteContent(Long contentId) {
        learningResourceRepository.deleteById(contentId);
    }

    public LearningResource contentDetail(Long contentId) {
        return learningResourceRepository.findById(contentId)
                .orElseThrow(() -> new ApiException("Content not found."));
    }

    public UserPayload adminProfile(String email) {
        return authService.me(email);
    }

    private LearningResource mapResource(LearningResource resource, ResourceRequest request, String authorName) {
        LearningResource target = resource == null ? new LearningResource() : resource;
        target.setTitle(request.title().trim());
        target.setType("Article");
        target.setTopic(request.topic().trim());
        target.setAuthorName(authorName);
        target.setDescription(request.description().trim());
        target.setContentBody(request.contentBody().trim());
        target.setResourceUrl(request.resourceUrl().trim());
        target.setStatus(request.status().trim().toUpperCase());
        target.setFeatured(request.featured());
        return target;
    }

    private DiscussionTopic mapDiscussion(DiscussionTopic discussion, AdminDiscussionRequest request, String authorName) {
        DiscussionTopic target = discussion == null ? new DiscussionTopic() : discussion;
        String contentBody = request.contentBody().trim();
        target.setTitle(request.title().trim());
        target.setCategory(request.category().trim());
        target.setAuthorName(authorName);
        target.setExcerpt(buildExcerpt(contentBody));
        target.setContentBody(contentBody);
        target.setStatus(request.status().trim().toUpperCase());
        if (discussion == null) {
            target.setReplyCount(0);
            target.setViewCount(0);
        }
        return target;
    }

    private List<Map<String, Object>> buildGrowthSeries() {
        List<Map<String, Object>> series = new ArrayList<>();
        List<UserAccount> users = userAccountRepository.findAll();
        List<LearningResource> resources = learningResourceRepository.findAll();

        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            long userCount = users.stream().filter(user -> month.equals(YearMonth.from(user.getCreatedAt()))).count();
            long contentCount = resources.stream()
                    .filter(resource -> resource.getCreatedAt() != null && month.equals(YearMonth.from(resource.getCreatedAt())))
                    .count();
            series.add(Map.of(
                    "name", month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    "users", userCount,
                    "content", contentCount
            ));
        }
        return series;
    }

    private List<Map<String, Object>> buildContentActivitySeries() {
        List<Map<String, Object>> series = new ArrayList<>();
        List<LearningResource> resources = learningResourceRepository.findAll();
        List<DiscussionTopic> discussions = discussionTopicRepository.findAll();

        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            long published = resources.stream()
                    .filter(resource -> resource.getCreatedAt() != null && month.equals(YearMonth.from(resource.getCreatedAt())))
                    .count();
            long discussionsCount = discussions.stream()
                    .filter(topic -> topic.getCreatedAt() != null && month.equals(YearMonth.from(topic.getCreatedAt())))
                    .count();
            series.add(Map.of(
                    "name", month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    "posts", published,
                    "discussions", discussionsCount
            ));
        }
        return series;
    }

    private List<Map<String, Object>> buildRecentActivity() {
        List<Map<String, Object>> activity = new ArrayList<>();

        userAccountRepository.findAll().stream()
                .sorted(Comparator.comparing(UserAccount::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(3)
                .forEach(user -> activity.add(activityItem("New user registered", user.getFullName() + " joined as " + user.getRole().name(), user.getCreatedAt())));

        learningResourceRepository.findAll().stream()
                .sorted(Comparator.comparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(3)
                .forEach(resource -> activity.add(activityItem("Content updated", resource.getTitle() + " is currently " + resource.getStatus(), resource.getCreatedAt())));

        discussionTopicRepository.findAll().stream()
                .sorted(Comparator.comparing(DiscussionTopic::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(3)
                .forEach(topic -> activity.add(activityItem("Discussion activity", topic.getTitle(), topic.getCreatedAt())));

        contactMessageRepository.findAll().stream()
                .sorted(Comparator.comparing(ContactMessage::getSubmittedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(3)
                .forEach(message -> activity.add(activityItem("Support inquiry", message.getSubject(), message.getSubmittedAt())));

        return activity.stream()
                .sorted(Comparator.comparing(
                        (Map<String, Object> item) -> (LocalDateTime) item.get("timestamp"),
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed())
                .limit(8)
                .map(item -> Map.of(
                        "title", item.get("title"),
                        "description", item.get("description"),
                        "timestamp", item.get("timestamp")
                ))
                .toList();
    }

    private Map<String, Object> activityItem(String title, String description, LocalDateTime timestamp) {
        return new LinkedHashMap<>(Map.of(
                "title", title,
                "description", description,
                "timestamp", timestamp == null ? LocalDateTime.now() : timestamp
        ));
    }

    private Map<String, Object> toUserMap(UserAccount user) {
        return Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "phone", user.getPhone(),
                "role", user.getRole().name(),
                "location", user.getLocation() == null ? "" : user.getLocation(),
                "bio", user.getBio() == null ? "" : user.getBio(),
                "createdAt", user.getCreatedAt()
        );
    }

    private UserPayload toPayload(UserAccount user) {
        return new UserPayload(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getLocation(),
                user.getBio()
        );
    }

    private String monthlyChange(long value) {
        return "+" + Math.max(0, value) + "";
    }

    private String exportUsersCsv() {
        StringBuilder builder = new StringBuilder("Id,Full Name,Email,Role,Phone,Location,Created At\n");
        userAccountRepository.findAll().forEach(user -> builder.append(csv(user.getId()))
                .append(',').append(csv(user.getFullName()))
                .append(',').append(csv(user.getEmail()))
                .append(',').append(csv(user.getRole().name()))
                .append(',').append(csv(user.getPhone()))
                .append(',').append(csv(user.getLocation()))
                .append(',').append(csv(String.valueOf(user.getCreatedAt())))
                .append('\n'));
        return builder.toString();
    }

    private String exportContentCsv() {
        StringBuilder builder = new StringBuilder("Id,Title,Status,Topic,Author,Created At\n");
        learningResourceRepository.findAll().forEach(item -> builder.append(csv(item.getId()))
                .append(',').append(csv(item.getTitle()))
                .append(',').append(csv(item.getStatus()))
                .append(',').append(csv(item.getTopic()))
                .append(',').append(csv(item.getAuthorName()))
                .append(',').append(csv(String.valueOf(item.getCreatedAt())))
                .append('\n'));
        return builder.toString();
    }

    private String exportModerationCsv() {
        StringBuilder builder = new StringBuilder("Id,Title,Category,Status,Replies,Views,Created At\n");
        discussionTopicRepository.findAll().forEach(item -> builder.append(csv(item.getId()))
                .append(',').append(csv(item.getTitle()))
                .append(',').append(csv(item.getCategory()))
                .append(',').append(csv(item.getStatus()))
                .append(',').append(csv(item.getReplyCount()))
                .append(',').append(csv(item.getViewCount()))
                .append(',').append(csv(String.valueOf(item.getCreatedAt())))
                .append('\n'));
        return builder.toString();
    }

    private String exportSupportCsv() {
        StringBuilder builder = new StringBuilder("Id,Name,Email,Subject,Status,Submitted At\n");
        contactMessageRepository.findAll().forEach(item -> builder.append(csv(item.getId()))
                .append(',').append(csv(item.getName()))
                .append(',').append(csv(item.getEmail()))
                .append(',').append(csv(item.getSubject()))
                .append(',').append(csv(item.getStatus()))
                .append(',').append(csv(String.valueOf(item.getSubmittedAt())))
                .append('\n'));
        return builder.toString();
    }

    private String csv(Object value) {
        String text = value == null ? "" : value.toString().replace("\"", "\"\"");
        return "\"" + text + "\"";
    }

    private Map<String, Object> buildUsersPreview() {
        List<String> columns = List.of("Id", "Full Name", "Email", "Role", "Phone", "Location", "Created At");
        List<Map<String, Object>> rows = userAccountRepository.findAll().stream()
                .sorted(Comparator.comparing(UserAccount::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(user -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("Id", user.getId());
                    row.put("Full Name", safeText(user.getFullName()));
                    row.put("Email", safeText(user.getEmail()));
                    row.put("Role", user.getRole().name());
                    row.put("Phone", safeText(user.getPhone()));
                    row.put("Location", safeText(user.getLocation()));
                    row.put("Created At", safeText(user.getCreatedAt()));
                    return row;
                })
                .toList();
        return buildPreviewResponse("User Activity Report", "users", columns, rows);
    }

    private Map<String, Object> buildContentPreview() {
        List<String> columns = List.of("Id", "Title", "Status", "Topic", "Author", "Created At");
        List<Map<String, Object>> rows = learningResourceRepository.findAll().stream()
                .sorted(Comparator.comparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("Id", item.getId());
                    row.put("Title", safeText(item.getTitle()));
                    row.put("Status", safeText(item.getStatus()));
                    row.put("Topic", safeText(item.getTopic()));
                    row.put("Author", safeText(item.getAuthorName()));
                    row.put("Created At", safeText(item.getCreatedAt()));
                    return row;
                })
                .toList();
        return buildPreviewResponse("Content Performance", "content", columns, rows);
    }

    private Map<String, Object> buildModerationPreview() {
        List<String> columns = List.of("Id", "Title", "Category", "Status", "Replies", "Views", "Created At");
        List<Map<String, Object>> rows = discussionTopicRepository.findAll().stream()
                .sorted(Comparator.comparing(DiscussionTopic::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("Id", item.getId());
                    row.put("Title", safeText(item.getTitle()));
                    row.put("Category", safeText(item.getCategory()));
                    row.put("Status", safeText(item.getStatus()));
                    row.put("Replies", item.getReplyCount());
                    row.put("Views", item.getViewCount());
                    row.put("Created At", safeText(item.getCreatedAt()));
                    return row;
                })
                .toList();
        return buildPreviewResponse("Discussion Moderation", "moderation", columns, rows);
    }

    private Map<String, Object> buildSupportPreview() {
        List<String> columns = List.of("Id", "Name", "Email", "Subject", "Status", "Submitted At");
        List<Map<String, Object>> rows = contactMessageRepository.findAll().stream()
                .sorted(Comparator.comparing(ContactMessage::getSubmittedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("Id", item.getId());
                    row.put("Name", safeText(item.getName()));
                    row.put("Email", safeText(item.getEmail()));
                    row.put("Subject", safeText(item.getSubject()));
                    row.put("Status", safeText(item.getStatus()));
                    row.put("Submitted At", safeText(item.getSubmittedAt()));
                    return row;
                })
                .toList();
        return buildPreviewResponse("Support Inbox", "support", columns, rows);
    }

    private Map<String, Object> buildPreviewResponse(String title, String key, List<String> columns, List<Map<String, Object>> rows) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("title", title);
        response.put("key", key);
        response.put("generatedAt", LocalDateTime.now());
        response.put("columns", columns);
        response.put("rows", rows);
        return response;
    }

    private String buildExcerpt(String contentBody) {
        String normalized = contentBody.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= 220) {
            return normalized;
        }
        return normalized.substring(0, 217) + "...";
    }

    private String safeText(Object value) {
        return value == null ? "" : value.toString();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
