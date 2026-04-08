package com.agrilink.backend.service;

import com.agrilink.backend.domain.ConnectionProfile;
import com.agrilink.backend.domain.Initiative;
import com.agrilink.backend.domain.InitiativeParticipant;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.domain.Opportunity;
import com.agrilink.backend.dto.AuthDtos.UserPayload;
import com.agrilink.backend.repository.ConnectionProfileRepository;
import com.agrilink.backend.repository.InitiativeParticipantRepository;
import com.agrilink.backend.repository.InitiativeRepository;
import com.agrilink.backend.repository.LearningResourceRepository;
import com.agrilink.backend.repository.OpportunityRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FarmerService {

    private final OpportunityRepository opportunityRepository;
    private final ConnectionProfileRepository connectionProfileRepository;
    private final InitiativeRepository initiativeRepository;
    private final InitiativeParticipantRepository initiativeParticipantRepository;
    private final LearningResourceRepository learningResourceRepository;
    private final AuthService authService;

    public Map<String, Object> dashboard(String email) {
        UserPayload user = authService.me(email);
        List<Map<String, Object>> initiatives = buildInitiatives(null);
        List<Map<String, Object>> connections = buildConnections(null, null);
        List<LearningResource> resources = buildPublishedArticleResources(null);
        List<Map<String, Object>> opportunities = buildOpportunities(null);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("user", user);
        response.put("stats", List.of(
                stat("Active Initiatives", initiatives.stream().filter(item -> "ACTIVE".equalsIgnoreCase(String.valueOf(item.get("status")))).count(), "#1B5E20", "initiatives"),
                stat("Connections", connections.size(), "#2E7D32", "connections"),
                stat("Resources Accessed", resources.size(), "#43A047", "resources"),
                stat("Live Opportunities", opportunities.size(), "#C9A961", "opportunities")
        ));
        response.put("quickActions", List.of(
                Map.of("label", "Explore Opportunities", "path", "/farmer/opportunities", "description", "Check current livelihood opportunities."),
                Map.of("label", "Connect with Experts", "path", "/farmer/connections", "description", "Reach agricultural experts and sector partners."),
                Map.of("label", "Access Resources", "path", "/farmer/resources", "description", "Open published articles and guides.")
        ));
        response.put("recentActivity", buildRecentActivity(initiatives, resources));
        return response;
    }

    public Map<String, Object> opportunities(String search) {
        List<Map<String, Object>> opportunities = buildOpportunities(search);
        return Map.of(
                "count", opportunities.size(),
                "items", opportunities
        );
    }

    public Map<String, Object> connections(String search, String category) {
        List<Map<String, Object>> connections = buildConnections(search, category);
        return Map.of(
                "stats", List.of(
                        Map.of("label", "Agricultural Experts", "value", connectionProfileRepository.countByCategoryIgnoreCase("Expert"), "color", "#1B5E20", "filterKey", "EXPERT"),
                        Map.of("label", "Organizations", "value", connectionProfileRepository.countByCategoryIgnoreCase("Organization"), "color", "#2E7D32", "filterKey", "ORGANIZATION"),
                        Map.of("label", "Fellow Farmers", "value", connectionProfileRepository.countByCategoryIgnoreCase("Farmer"), "color", "#43A047", "filterKey", "FARMER")
                ),
                "items", connections
        );
    }

    public Map<String, Object> initiatives(String search) {
        List<Map<String, Object>> initiatives = buildInitiatives(search);
        long activeCount = initiatives.stream()
                .filter(item -> "ACTIVE".equalsIgnoreCase(String.valueOf(item.get("status"))))
                .count();
        long completedCount = initiatives.stream()
                .filter(item -> "COMPLETED".equalsIgnoreCase(String.valueOf(item.get("status"))))
                .count();

        return Map.of(
                "items", initiatives,
                "summary", Map.of(
                        "all", initiatives.size(),
                        "active", activeCount,
                        "completed", completedCount,
                        "current", initiatives.isEmpty() ? 0 : 1
                )
        );
    }

    public Map<String, Object> resources(String search) {
        List<LearningResource> resources = buildPublishedArticleResources(search);
        return Map.of(
                "categories", List.of(
                        Map.of("label", "Articles & Guides", "count", resources.size(), "color", "#1B5E20")
                ),
                "items", resources
        );
    }

    private List<Map<String, Object>> buildConnections(String search, String category) {
        return connectionProfileRepository.findAll().stream()
                .filter(item -> !hasText(search)
                        || containsIgnoreCase(item.getName(), search)
                        || containsIgnoreCase(item.getSpecialty(), search)
                        || containsIgnoreCase(item.getOrganization(), search)
                        || containsIgnoreCase(item.getLocation(), search))
                .filter(item -> !hasText(category) || connectionMatches(item, category))
                .sorted(Comparator.comparing(ConnectionProfile::getCategory).thenComparing(ConnectionProfile::getName))
                .map(this::toConnectionMap)
                .toList();
    }

    private List<Map<String, Object>> buildInitiatives(String search) {
        return initiativeRepository.findAll().stream()
                .filter(item -> !hasText(search)
                        || containsIgnoreCase(item.getTitle(), search)
                        || containsIgnoreCase(item.getStatus(), search)
                        || containsIgnoreCase(item.getSummary(), search))
                .sorted(Comparator
                        .comparing((Initiative item) -> !"ACTIVE".equalsIgnoreCase(item.getStatus()))
                        .thenComparing(Initiative::getStartDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toInitiativeMap)
                .toList();
    }

    private List<LearningResource> buildPublishedArticleResources(String search) {
        return learningResourceRepository.findAll().stream()
                .filter(item -> "PUBLISHED".equalsIgnoreCase(item.getStatus()))
                .filter(item -> "Article".equalsIgnoreCase(item.getType()))
                .filter(item -> !hasText(search)
                        || containsIgnoreCase(item.getTitle(), search)
                        || containsIgnoreCase(item.getTopic(), search)
                        || containsIgnoreCase(item.getAuthorName(), search))
                .sorted(Comparator
                        .comparing((LearningResource item) -> !item.isFeatured())
                        .thenComparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private List<Map<String, Object>> buildOpportunities(String search) {
        return opportunityRepository.findAll().stream()
                .filter(item -> item.getDeadline() == null || !item.getDeadline().isBefore(LocalDate.now()))
                .filter(item -> !hasText(search)
                        || containsIgnoreCase(item.getTitle(), search)
                        || containsIgnoreCase(item.getCategory(), search)
                        || containsIgnoreCase(item.getOrganization(), search))
                .sorted(Comparator
                        .comparing((Opportunity item) -> !item.isFeatured())
                        .thenComparing(Opportunity::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toOpportunityMap)
                .toList();
    }

    private List<Map<String, Object>> buildRecentActivity(
            List<Map<String, Object>> initiatives,
            List<LearningResource> resources
    ) {
        List<Map<String, Object>> activity = new ArrayList<>();

        resources.stream()
                .limit(2)
                .filter(resource -> resource.getCreatedAt() != null)
                .forEach(resource -> activity.add(activity(
                        "New article available",
                        resource.getTitle() + " by " + resource.getAuthorName(),
                        resource.getCreatedAt()
                )));

        initiativeParticipantRepository.findTop4ByOrderByJoinedAtDesc().stream()
                .limit(2)
                .forEach(participant -> activity.add(activity(
                        "New initiative participation",
                        participant.getUser().getFullName() + " joined " + participant.getInitiative().getTitle() + ".",
                        participant.getJoinedAt()
                )));

        initiatives.stream()
                .limit(1)
                .forEach(item -> activity.add(activity(
                        "Current initiative update",
                        item.get("title") + " now shows " + item.get("liveParticipantCount") + " live participants.",
                        initiativeDate(item)
                )));

        return activity.stream()
                .sorted(Comparator.comparing(
                        (Map<String, Object> item) -> (LocalDateTime) item.get("timestamp"),
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .map(item -> Map.of(
                        "title", item.get("title"),
                        "description", item.get("description"),
                        "occurredAt", item.get("timestamp")
                ))
                .toList();
    }

    private Map<String, Object> toConnectionMap(ConnectionProfile item) {
        String category = item.getCategory() == null ? "" : item.getCategory();
        String profileType = switch (category.toLowerCase()) {
            case "expert" -> "Agricultural Expert";
            case "organization" -> "Organization";
            case "farmer" -> "Fellow Farmer";
            default -> category;
        };

        return Map.of(
                "id", item.getId(),
                "name", item.getName(),
                "category", profileType,
                "organization", item.getOrganization(),
                "location", item.getLocation(),
                "specialty", item.getSpecialty(),
                "contactEmail", item.getContactEmail(),
                "about", item.getName() + " works with " + item.getOrganization() + " in " + item.getLocation() + " and focuses on " + item.getSpecialty() + ".",
                "supportAreas", List.of(item.getSpecialty(), item.getLocation(), profileType)
        );
    }

    private Map<String, Object> toInitiativeMap(Initiative item) {
        List<Map<String, Object>> participants = buildInitiativeParticipants(item);
        LocalDate startDate = item.getStartDate();
        LocalDate endDate = item.getEndDate();
        String schedule = startDate == null
                ? "Schedule not available"
                : endDate == null
                        ? "Started on " + startDate
                        : "From " + startDate + " to " + endDate;

        Map<String, Object> initiative = new LinkedHashMap<>();
        initiative.put("id", item.getId());
        initiative.put("title", item.getTitle());
        initiative.put("summary", item.getSummary());
        initiative.put("status", item.getStatus());
        initiative.put("ownerName", item.getOwnerName());
        initiative.put("participantCount", participants.size());
        initiative.put("liveParticipantCount", participants.size());
        initiative.put("participants", participants);
        initiative.put("startDate", item.getStartDate());
        initiative.put("endDate", item.getEndDate());
        initiative.put("schedule", schedule);
        initiative.put(
                "detailBody",
                item.getSummary() + " This initiative view is linked to the live participant records stored in the platform, so the people listed here and the count shown in the farmer portal are pulled from actual participating users."
        );
        return initiative;
    }

    private List<Map<String, Object>> buildInitiativeParticipants(Initiative initiative) {
        return initiativeParticipantRepository.findByInitiative_IdOrderByJoinedAtDesc(initiative.getId()).stream()
                .map(this::toParticipantMap)
                .toList();
    }

    private Map<String, Object> toParticipantMap(InitiativeParticipant participant) {
        return Map.of(
                "id", participant.getUser().getId(),
                "fullName", participant.getUser().getFullName(),
                "role", displayRole(participant.getUser().getRole().name()),
                "location", participant.getUser().getLocation() == null ? "Location not set" : participant.getUser().getLocation(),
                "bio", participant.getUser().getBio() == null ? "Active platform participant." : participant.getUser().getBio(),
                "joinedAt", participant.getJoinedAt()
        );
    }

    private Map<String, Object> toOpportunityMap(Opportunity item) {
        String status = item.getDeadline() != null && item.getDeadline().isBefore(LocalDate.now()) ? "Closed" : "Open";
        return Map.of(
                "id", item.getId(),
                "title", item.getTitle(),
                "organization", item.getOrganization(),
                "location", item.getLocation(),
                "category", item.getCategory(),
                "description", item.getDescription(),
                "deadline", item.getDeadline(),
                "featured", item.isFeatured(),
                "status", status,
                "detailBody", item.getDescription() + " This opportunity is currently available through the platform for farmers looking to improve livelihood, training, or market access."
        );
    }

    private String displayRole(String role) {
        return switch (role) {
            case "FARMER" -> "Farmer";
            case "EXPERT" -> "Agricultural Expert";
            case "PUBLIC" -> "Public";
            case "ADMIN" -> "Admin";
            default -> role;
        };
    }

    private Map<String, Object> stat(String label, long value, String color, String key) {
        return Map.of("label", label, "value", value, "color", color, "key", key);
    }

    private Map<String, Object> activity(String title, String description, LocalDateTime timestamp) {
        return Map.of("title", title, "description", description, "timestamp", timestamp);
    }

    private LocalDateTime initiativeDate(Map<String, Object> initiative) {
        LocalDate startDate = (LocalDate) initiative.get("startDate");
        return startDate == null ? LocalDateTime.now().minusDays(1) : startDate.atStartOfDay();
    }

    private boolean connectionMatches(ConnectionProfile item, String category) {
        return switch (category.toUpperCase()) {
            case "EXPERT" -> "Expert".equalsIgnoreCase(item.getCategory());
            case "ORGANIZATION" -> "Organization".equalsIgnoreCase(item.getCategory());
            case "FARMER" -> "Farmer".equalsIgnoreCase(item.getCategory());
            default -> true;
        };
    }

    private boolean containsIgnoreCase(String value, String search) {
        return value != null && value.toLowerCase().contains(search.toLowerCase());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
