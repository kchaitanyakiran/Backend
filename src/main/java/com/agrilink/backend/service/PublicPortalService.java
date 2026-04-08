package com.agrilink.backend.service;

import com.agrilink.backend.domain.DiscussionTopic;
import com.agrilink.backend.domain.Initiative;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.domain.Role;
import com.agrilink.backend.dto.PortalDtos.DiscussionRequest;
import com.agrilink.backend.repository.DiscussionTopicRepository;
import com.agrilink.backend.repository.ExpertSessionRepository;
import com.agrilink.backend.repository.InitiativeRepository;
import com.agrilink.backend.repository.LearningResourceRepository;
import com.agrilink.backend.repository.UserAccountRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PublicPortalService {

    private final LearningResourceRepository learningResourceRepository;
    private final DiscussionTopicRepository discussionTopicRepository;
    private final UserAccountRepository userAccountRepository;
    private final ExpertSessionRepository expertSessionRepository;
    private final InitiativeRepository initiativeRepository;

    public Map<String, Object> explore() {
        List<LearningResource> publishedArticles = publishedArticles();
        List<DiscussionTopic> discussions = sortedDiscussions();
        List<Initiative> supportInitiatives = sortedInitiatives();
        List<Object> expertSessions = expertSessionRepository.findAll().stream()
                .sorted(Comparator.comparing(item -> item.getSessionDate(), Comparator.nullsLast(Comparator.naturalOrder())))
                .map(item -> (Object) item)
                .toList();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("categories", List.of(
                Map.of("name", "Published Articles", "count", publishedArticles.size(), "color", "#1B5E20", "filterKey", "ARTICLES"),
                Map.of("name", "Community Discussions", "count", discussions.size(), "color", "#2E7D32", "filterKey", "DISCUSSIONS"),
                Map.of("name", "Farmer Initiatives", "count", supportInitiatives.size(), "color", "#43A047", "filterKey", "SUPPORT"),
                Map.of("name", "Expert Sessions", "count", expertSessions.size(), "color", "#C9A961", "filterKey", "SESSIONS")
        ));
        response.put("featured", publishedArticles);
        response.put("discussions", discussions);
        response.put("supportItems", supportInitiatives);
        response.put("expertSessions", expertSessions);
        response.put("trendingTopics", Stream.concat(
                        publishedArticles.stream().map(LearningResource::getTopic),
                        discussions.stream().map(DiscussionTopic::getCategory)
                )
                .filter(topic -> topic != null && !topic.isBlank())
                .distinct()
                .limit(8)
                .toList());
        return response;
    }

    public Map<String, Object> discussions() {
        return Map.of(
                "stats", List.of(
                        Map.of("label", "Active Discussions", "value", discussionTopicRepository.countByStatusIgnoreCase("ACTIVE"), "color", "#1B5E20"),
                        Map.of("label", "Total Posts", "value", discussionTopicRepository.count(), "color", "#2E7D32"),
                        Map.of("label", "Community Members", "value", userAccountRepository.count(), "color", "#43A047")
                ),
                "items", sortedDiscussions()
        );
    }

    public Map<String, Object> learn() {
        List<LearningResource> articleItems = publishedArticles();

        return Map.of(
                "categories", List.of(
                        Map.of("label", "Articles & Guides", "count", articleItems.size(), "color", "#1B5E20")
                ),
                "items", articleItems
        );
    }

    public Map<String, Object> support() {
        List<Initiative> initiatives = sortedInitiatives();
        int participantCount = initiatives.stream().mapToInt(Initiative::getParticipantCount).sum();

        return Map.of(
                "stats", List.of(
                        Map.of("label", "Active Initiatives", "value", initiatives.stream().filter(item -> "ACTIVE".equalsIgnoreCase(item.getStatus())).count(), "color", "#1B5E20"),
                        Map.of("label", "Community Members", "value", userAccountRepository.countByRole(Role.PUBLIC) + userAccountRepository.countByRole(Role.EXPERT) + userAccountRepository.countByRole(Role.FARMER), "color", "#2E7D32"),
                        Map.of("label", "Participants", "value", participantCount, "color", "#43A047")
                ),
                "items", initiatives
        );
    }

    public Map<String, Object> impact() {
        long farmerCount = userAccountRepository.countByRole(Role.FARMER);
        long expertCount = userAccountRepository.countByRole(Role.EXPERT);
        long publicCount = userAccountRepository.countByRole(Role.PUBLIC);
        long sessionCount = expertSessionRepository.count();
        long initiativeCount = initiativeRepository.findAll().stream()
                .filter(item -> item.getStatus() != null && item.getStatus().equalsIgnoreCase("ACTIVE"))
                .count();
        long farmerParticipantCount = initiativeRepository.findAll().stream()
                .mapToLong(Initiative::getParticipantCount)
                .sum();
        long discussionCount = discussionTopicRepository.count();
        long resourceCount = learningResourceRepository.count();
        long publishedResourceCount = learningResourceRepository.countByStatusIgnoreCase("PUBLISHED");
        long opportunityConnectionCount = farmerCount + resourceCount + discussionCount;

        return Map.of(
                "stats", List.of(
                        Map.of(
                                "value", farmerCount,
                                "label", "Registered Farmers",
                                "description", "Farmers currently using the platform for resources, opportunities, and support.",
                                "icon", "users",
                                "color", "#1B5E20"
                        ),
                        Map.of(
                                "value", sessionCount,
                                "label", "Expert Sessions",
                                "description", "Live expert session records currently available in the application.",
                                "icon", "graduation-cap",
                                "color", "#2E7D32"
                        ),
                        Map.of(
                                "value", initiativeCount,
                                "label", "Active Initiatives",
                                "description", "Current active initiatives running through the platform ecosystem.",
                                "icon", "sprout",
                                "color", "#5D4037"
                        ),
                        Map.of(
                                "value", farmerParticipantCount,
                                "label", "Initiative Participants",
                                "description", "Total live participant count across farmer initiatives.",
                                "icon", "trending-up",
                                "color", "#C9A961"
                        )
                ),
                "areas", List.of(
                        Map.of(
                                "title", "Farmer Livelihood",
                                "description", "AgriLink currently connects farmers with " + resourceCount + " learning resources and " + initiativeCount + " active initiatives that can improve farm decisions, market readiness, and resilience.",
                                "points", List.of(
                                        farmerCount + " farmers are registered in the application right now.",
                                        publishedResourceCount + " published resources are available for practical use.",
                                        opportunityConnectionCount + " total ecosystem touchpoints are active across farmers, resources, and discussions."
                                ),
                                "icon", "badge-indian-rupee",
                                "color", "#1B5E20"
                        ),
                        Map.of(
                                "title", "Agricultural Awareness",
                                "description", "Public-facing engagement is visible through live discussions and farmer initiatives that make farming more understandable and actionable for society.",
                                "points", List.of(
                                        discussionCount + " community discussions are available for awareness and dialogue.",
                                        initiativeCount + " active farmer initiatives are currently visible on the platform.",
                                        publicCount + " public users are part of the live application community."
                                ),
                                "icon", "globe-2",
                                "color", "#C9A961"
                        ),
                        Map.of(
                                "title", "Knowledge Sharing",
                                "description", "Experts and platform teams are actively creating value through live sessions, educational content, and moderated information flow.",
                                "points", List.of(
                                        expertCount + " expert accounts are contributing to the ecosystem.",
                                        sessionCount + " expert sessions are stored as current platform knowledge activities.",
                                        publishedResourceCount + " published learning items are helping farmers and the public access verified information."
                                ),
                                "icon", "graduation-cap",
                                "color", "#2E7D32"
                        )
                ),
                "stories", List.of(
                        Map.of(
                                "title", "Connecting Farmers to Opportunities",
                                "text", "The platform is currently linking " + farmerCount + " farmers with live resources, initiatives, and discussions instead of leaving them to search across disconnected systems."
                        ),
                        Map.of(
                                "title", "Improving Cross-Sector Collaboration",
                                "text", "AgriLink now has " + expertCount + " experts, " + publicCount + " public users, and active administrative workflows working on the same platform data."
                        ),
                        Map.of(
                                "title", "Inspiring Society About Farming",
                                "text", discussionCount + " discussions and " + initiativeCount + " active farmer initiatives are helping the application keep agriculture visible to the larger community."
                        )
                )
        );
    }

    public DiscussionTopic createDiscussion(DiscussionRequest request) {
        DiscussionTopic topic = DiscussionTopic.builder()
                .title(request.title().trim())
                .category(request.category().trim())
                .excerpt(request.excerpt().trim())
                .contentBody(request.contentBody().trim())
                .authorName(request.authorName().trim())
                .status("ACTIVE")
                .replyCount(0)
                .viewCount(0)
                .build();
        return discussionTopicRepository.save(topic);
    }

    private List<LearningResource> publishedArticles() {
        return learningResourceRepository.findAll().stream()
                .filter(item -> item.getType() != null && item.getType().equalsIgnoreCase("Article"))
                .filter(item -> item.getStatus() == null || item.getStatus().equalsIgnoreCase("PUBLISHED"))
                .sorted(Comparator
                        .comparing((LearningResource item) -> !item.isFeatured())
                        .thenComparing(LearningResource::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private List<DiscussionTopic> sortedDiscussions() {
        return discussionTopicRepository.findAll().stream()
                .sorted(Comparator.comparing(DiscussionTopic::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    private List<Initiative> sortedInitiatives() {
        return initiativeRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Initiative item) -> !"ACTIVE".equalsIgnoreCase(item.getStatus()))
                        .thenComparing(Initiative::getStartDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
}
