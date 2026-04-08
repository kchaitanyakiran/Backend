package com.agrilink.backend.service;

import com.agrilink.backend.domain.ExpertQuery;
import com.agrilink.backend.domain.ExpertSession;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.dto.PortalDtos.ExpertQueryAnswerRequest;
import com.agrilink.backend.dto.PortalDtos.ResourceRequest;
import com.agrilink.backend.dto.PortalDtos.SessionRequest;
import com.agrilink.backend.exception.ApiException;
import com.agrilink.backend.repository.ExpertQueryRepository;
import com.agrilink.backend.repository.ExpertSessionRepository;
import com.agrilink.backend.repository.LearningResourceRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExpertService {

    private final LearningResourceRepository learningResourceRepository;
    private final ExpertQueryRepository expertQueryRepository;
    private final ExpertSessionRepository expertSessionRepository;
    private final AuthService authService;

    public Map<String, Object> dashboard() {
        long publishedContent = learningResourceRepository.countByStatusIgnoreCase("PUBLISHED");
        long answeredQueries = expertQueryRepository.countByStatusIgnoreCase("ANSWERED");
        long totalQueries = expertQueryRepository.count();
        long upcomingSessions = expertSessionRepository.countByStatusIgnoreCase("SCHEDULED");
        long farmersHelped = expertQueryRepository.findAll().stream()
                .map(query -> query.getFarmerName() == null ? "" : query.getFarmerName().trim().toLowerCase())
                .filter(name -> !name.isBlank())
                .distinct()
                .count()
                + expertSessionRepository.findAll().stream().mapToInt(ExpertSession::getRegisteredCount).sum();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("stats", List.of(
                Map.of("label", "Published Content", "value", publishedContent, "color", "#1B5E20"),
                Map.of("label", "Answered Queries", "value", answeredQueries, "color", "#2E7D32"),
                Map.of("label", "Upcoming Sessions", "value", upcomingSessions, "color", "#43A047"),
                Map.of("label", "Farmers Helped", "value", farmersHelped, "color", "#C9A961")
        ));
        response.put("impact", Map.of(
                "contentReach", publishedContent + expertSessionRepository.findAll().stream().mapToInt(ExpertSession::getRegisteredCount).sum(),
                "responsesGiven", answeredQueries,
                "activeSessions", upcomingSessions,
                "queryCoverage", totalQueries == 0 ? 0 : Math.round((answeredQueries * 100.0) / totalQueries)
        ));
        response.put("queries", sortedQueries());
        response.put("sessions", sortedSessions());
        response.put("resources", sortedResources());
        response.put("quickActions", List.of(
                Map.of("label", "Create Content", "path", "/expert/content", "description", "Write a new article guide for farmers."),
                Map.of("label", "Answer Queries", "path", "/expert/queries", "description", "Respond to pending farmer questions."),
                Map.of("label", "Schedule Session", "path", "/expert/sessions", "description", "Plan a live guidance session.")
        ));
        response.put("recentActivity", buildRecentActivity());
        return response;
    }

    public Map<String, Object> content() {
        return Map.of(
                "stats", List.of(
                        Map.of("label", "Published Guides", "value", learningResourceRepository.countByStatusIgnoreCase("PUBLISHED"), "color", "#1B5E20"),
                        Map.of("label", "Draft Guides", "value", learningResourceRepository.countByStatusIgnoreCase("DRAFT"), "color", "#2E7D32"),
                        Map.of("label", "Pending Review", "value", learningResourceRepository.countByStatusIgnoreCase("PENDING_REVIEW"), "color", "#C9A961")
                ),
                "items", sortedResources()
        );
    }

    public Map<String, Object> queries() {
        return Map.of(
                "stats", List.of(
                        Map.of("label", "Pending Queries", "value", expertQueryRepository.countByStatusIgnoreCase("PENDING"), "color", "#C9A961"),
                        Map.of("label", "Answered Queries", "value", expertQueryRepository.countByStatusIgnoreCase("ANSWERED"), "color", "#1B5E20"),
                        Map.of("label", "Total Queries", "value", expertQueryRepository.count(), "color", "#2E7D32")
                ),
                "items", sortedQueries()
        );
    }

    public Map<String, Object> sessions() {
        return Map.of(
                "stats", List.of(
                        Map.of("label", "Upcoming Sessions", "value", expertSessionRepository.countByStatusIgnoreCase("SCHEDULED"), "color", "#1B5E20"),
                        Map.of("label", "Completed Sessions", "value", expertSessionRepository.countByStatusIgnoreCase("COMPLETED"), "color", "#2E7D32"),
                        Map.of("label", "Total Participants", "value", expertSessionRepository.findAll().stream().mapToInt(ExpertSession::getRegisteredCount).sum(), "color", "#43A047")
                ),
                "items", sortedSessions()
        );
    }

    public LearningResource createContent(String email, ResourceRequest request) {
        String authorName = authService.getByEmail(email).getFullName();
        LearningResource resource = LearningResource.builder()
                .title(request.title().trim())
                .type("Article")
                .topic(request.topic().trim())
                .authorName(authorName)
                .description(request.description().trim())
                .contentBody(request.contentBody().trim())
                .resourceUrl(request.resourceUrl().trim())
                .status(request.status().trim())
                .featured(request.featured())
                .build();
        return learningResourceRepository.save(resource);
    }

    public ExpertSession createSession(SessionRequest request) {
        ExpertSession session = ExpertSession.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .sessionDate(LocalDateTime.parse(request.sessionDate()))
                .status("SCHEDULED")
                .attendeeCapacity(request.attendeeCapacity())
                .registeredCount(0)
                .build();
        return expertSessionRepository.save(session);
    }

    public ExpertQuery answerQuery(Long queryId, ExpertQueryAnswerRequest request) {
        ExpertQuery query = expertQueryRepository.findById(queryId)
                .orElseThrow(() -> new ApiException("Expert query not found."));
        query.setStatus("ANSWERED");
        query.setAnswerBody(request.answerBody().trim());
        query.setAnsweredAt(LocalDateTime.now());
        return expertQueryRepository.save(query);
    }

    private List<LearningResource> sortedResources() {
        return learningResourceRepository.findAll().stream()
                .filter(item -> item.getType() == null || item.getType().equalsIgnoreCase("Article"))
                .sorted(Comparator.comparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    private List<ExpertQuery> sortedQueries() {
        return expertQueryRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((ExpertQuery query) -> !"PENDING".equalsIgnoreCase(query.getStatus()))
                        .thenComparing(ExpertQuery::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private List<ExpertSession> sortedSessions() {
        return expertSessionRepository.findAll().stream()
                .sorted(Comparator.comparing(ExpertSession::getSessionDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private List<Map<String, Object>> buildRecentActivity() {
        List<Map<String, Object>> queryActivity = sortedQueries().stream()
                .limit(3)
                .map(query -> Map.<String, Object>of(
                        "title", query.getStatus().equalsIgnoreCase("ANSWERED") ? "Query answered" : "Query pending",
                        "description", query.getFarmerName() + " asked about " + query.getTopic(),
                        "timestamp", query.getAnsweredAt() == null ? query.getSubmittedAt() : query.getAnsweredAt()
                ))
                .toList();
        List<Map<String, Object>> sessionActivity = sortedSessions().stream()
                .limit(2)
                .map(session -> Map.<String, Object>of(
                        "title", "Session scheduled",
                        "description", session.getTitle() + " has " + session.getRegisteredCount() + " registered farmers.",
                        "timestamp", session.getSessionDate()
                ))
                .toList();

        return java.util.stream.Stream.concat(queryActivity.stream(), sessionActivity.stream())
                .sorted(Comparator.comparing(
                        (Map<String, Object> item) -> (LocalDateTime) item.get("timestamp"),
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(5)
                .toList();
    }
}
