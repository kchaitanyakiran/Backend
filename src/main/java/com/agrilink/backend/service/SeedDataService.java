package com.agrilink.backend.service;

import com.agrilink.backend.domain.ConnectionProfile;
import com.agrilink.backend.domain.DiscussionTopic;
import com.agrilink.backend.domain.ExpertQuery;
import com.agrilink.backend.domain.ExpertSession;
import com.agrilink.backend.domain.Initiative;
import com.agrilink.backend.domain.InitiativeParticipant;
import com.agrilink.backend.domain.LearningResource;
import com.agrilink.backend.domain.Opportunity;
import com.agrilink.backend.domain.Role;
import com.agrilink.backend.domain.SupportCampaign;
import com.agrilink.backend.domain.UserAccount;
import com.agrilink.backend.repository.ConnectionProfileRepository;
import com.agrilink.backend.repository.DiscussionTopicRepository;
import com.agrilink.backend.repository.ExpertQueryRepository;
import com.agrilink.backend.repository.ExpertSessionRepository;
import com.agrilink.backend.repository.InitiativeRepository;
import com.agrilink.backend.repository.InitiativeParticipantRepository;
import com.agrilink.backend.repository.LearningResourceRepository;
import com.agrilink.backend.repository.OpportunityRepository;
import com.agrilink.backend.repository.SupportCampaignRepository;
import com.agrilink.backend.repository.UserAccountRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SeedDataService implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final OpportunityRepository opportunityRepository;
    private final ConnectionProfileRepository connectionProfileRepository;
    private final InitiativeRepository initiativeRepository;
    private final InitiativeParticipantRepository initiativeParticipantRepository;
    private final LearningResourceRepository learningResourceRepository;
    private final ExpertQueryRepository expertQueryRepository;
    private final ExpertSessionRepository expertSessionRepository;
    private final DiscussionTopicRepository discussionTopicRepository;
    private final SupportCampaignRepository supportCampaignRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedOpportunities();
        seedConnections();
        seedInitiatives();
        seedInitiativeParticipants();
        seedResources();
        seedExpertData();
        seedCommunity();
        normalizeExistingRecords();
    }

    private void seedUsers() {
        upsertUser("farmer@agrilink.com", "Ravi Patil", "+91 9876543210", "farmer@27", Role.FARMER, "Nashik, Maharashtra", "Fruit grower focused on water-smart cultivation.");
        upsertUser("sneha.farmer@agrilink.com", "Sneha Kale", "+91 9876501122", "farmer@27", Role.FARMER, "Satara, Maharashtra", "Polyhouse vegetable farmer working on pest control and market timing.");
        upsertUser("ramesh.farmer@agrilink.com", "Ramesh Jadhav", "+91 9876503344", "farmer@27", Role.FARMER, "Sangli, Maharashtra", "Dryland millet and pulse grower focused on climate-resilient cropping.");
        upsertUser("expert@agrilink.com", "Priya Menon", "+91 9988776655", "expert@27", Role.EXPERT, "Pune, Maharashtra", "Agronomy specialist helping farmers improve soil health.");
        upsertUser("anil.expert@agrilink.com", "Dr. Anil Deshmukh", "+91 9988702233", "expert@27", Role.EXPERT, "Nagpur, Maharashtra", "Irrigation and farm mechanization advisor for smallholder farms.");
        upsertUser("meera.expert@agrilink.com", "Meera Nair", "+91 9988704455", "expert@27", Role.EXPERT, "Coimbatore, Tamil Nadu", "Post-harvest and market linkage specialist for horticulture crops.");
        upsertUser("admin@agrilink.com", "Admin User", "+91 9000000000", "admin@27", Role.ADMIN, "AgriLink HQ", "Platform administrator.");
        upsertUser("public@agrilink.com", "Asha Kulkarni", "+91 9111111111", "public@27", Role.PUBLIC, "Bengaluru, Karnataka", "Community member exploring agricultural innovation.");
        upsertUser("rohan.public@agrilink.com", "Rohan Iyer", "+91 9111122222", "public@27", Role.PUBLIC, "Hyderabad, Telangana", "Volunteer supporting farmer awareness and urban agriculture discussions.");
    }

    private void seedOpportunities() {
        if (opportunityRepository.count() > 0) {
            return;
        }
        opportunityRepository.save(Opportunity.builder().title("Organic Farming Grant").organization("Green Earth Foundation").location("Maharashtra").category("Grant").description("Funding support for farmers transitioning to certified organic practices.").deadline(LocalDate.now().plusDays(24)).featured(true).build());
        opportunityRepository.save(Opportunity.builder().title("Drip Irrigation Subsidy").organization("State Agriculture Department").location("Karnataka").category("Subsidy").description("Subsidy program for water-efficient irrigation upgrades.").deadline(LocalDate.now().plusDays(18)).featured(true).build());
        opportunityRepository.save(Opportunity.builder().title("Export Readiness Workshop").organization("Agri Export Council").location("Online").category("Training").description("Hands-on training on quality, packaging, and compliance for export crops.").deadline(LocalDate.now().plusDays(12)).featured(false).build());
    }

    private void seedConnections() {
        if (connectionProfileRepository.count() > 0) {
            return;
        }
        connectionProfileRepository.save(ConnectionProfile.builder().name("Dr. Priya Menon").category("Expert").organization("Soil Health Lab").location("Pune").specialty("Soil testing and nutrient planning").contactEmail("expert@agrilink.com").build());
        connectionProfileRepository.save(ConnectionProfile.builder().name("FarmGrow Cooperative").category("Organization").organization("FarmGrow Cooperative").location("Nashik").specialty("Collective procurement and market linkage").contactEmail("hello@farmgrow.org").build());
        connectionProfileRepository.save(ConnectionProfile.builder().name("Ramesh Jadhav").category("Farmer").organization("Jadhav Farms").location("Satara").specialty("Protected cultivation and tomato farming").contactEmail("ramesh@jadhavfarms.in").build());
    }

    private void seedInitiatives() {
        if (initiativeRepository.count() > 0) {
            return;
        }
        initiativeRepository.save(Initiative.builder().title("Village Compost Circle").summary("Community composting initiative that converts farm waste into bio-rich manure.").status("ACTIVE").ownerName("Ravi Patil").participantCount(23).startDate(LocalDate.now().minusDays(30)).endDate(null).build());
        initiativeRepository.save(Initiative.builder().title("Women Farmer Market Linkage").summary("Market access initiative connecting women-led farms with urban retailers.").status("ACTIVE").ownerName("Asha Kulkarni").participantCount(18).startDate(LocalDate.now().minusDays(45)).endDate(null).build());
        initiativeRepository.save(Initiative.builder().title("Monsoon Readiness Drive").summary("Pre-season soil prep and drainage awareness campaign.").status("COMPLETED").ownerName("Admin User").participantCount(41).startDate(LocalDate.now().minusDays(90)).endDate(LocalDate.now().minusDays(20)).build());
    }

    private void seedInitiativeParticipants() {
        ensureInitiativeParticipant("Village Compost Circle", "farmer@agrilink.com", LocalDateTime.now().minusDays(18));
        ensureInitiativeParticipant("Village Compost Circle", "expert@agrilink.com", LocalDateTime.now().minusDays(11));
        ensureInitiativeParticipant("Village Compost Circle", "public@agrilink.com", LocalDateTime.now().minusDays(6));

        ensureInitiativeParticipant("Women Farmer Market Linkage", "public@agrilink.com", LocalDateTime.now().minusDays(21));
        ensureInitiativeParticipant("Women Farmer Market Linkage", "farmer@agrilink.com", LocalDateTime.now().minusDays(14));
        ensureInitiativeParticipant("Women Farmer Market Linkage", "expert@agrilink.com", LocalDateTime.now().minusDays(8));

        ensureInitiativeParticipant("Monsoon Readiness Drive", "farmer@agrilink.com", LocalDateTime.now().minusDays(58));
        ensureInitiativeParticipant("Monsoon Readiness Drive", "expert@agrilink.com", LocalDateTime.now().minusDays(47));
    }

    private void seedResources() {
        ensureResource("Drip Irrigation Basics", "Smart Irrigation", "Priya Menon", "A practical article guide to selecting and maintaining drip systems.", "Drip irrigation helps farmers save water, improve crop uniformity, and reduce labor pressure. Start by mapping the field, selecting laterals suited to crop spacing, and planning filtration carefully. Regular flushing, leak checks, and fertigation scheduling keep the system efficient through the season.", "/resources/drip-irrigation-basics", "PUBLISHED", true);
        ensureResource("Soil Testing Field Guide", "Soil Health", "AgriLink Research Desk", "Step-by-step article guide for collecting soil samples and understanding reports.", "Soil testing should begin with representative sampling. Divide the field into similar zones, collect multiple cores from each zone, mix the sample thoroughly, and avoid contamination. Once the report is generated, align fertilizer decisions with nutrient deficiencies, crop stage, and irrigation availability instead of applying blanket recommendations.", "/resources/soil-testing-field-guide", "PUBLISHED", true);
        ensureResource("Market Price Decision Guide", "Market Trends", "Meera Nair", "Article guide for reading local price movement before harvest and sale decisions.", "Market intelligence helps farmers decide when to harvest, hold, aggregate, or negotiate. This guide explains how to compare mandi prices, local trader demand, storage cost, transport timing, and quality grades before choosing a selling window.", "/resources/market-price-decision-guide", "DRAFT", false);
        ensureResource("Climate-Smart Farming Guide", "Climate Resilience", "AgriLink Learning Center", "Article guide on resilient farming practices under shifting weather patterns.", "Climate-smart farming is built on risk reduction, resilience, and resource efficiency. Farmers can strengthen resilience by diversifying crops, adjusting sowing windows, harvesting rainwater, improving soil organic matter, and preparing contingency plans for pest outbreaks and heat stress.", "/resources/climate-smart-farming-guide", "PENDING_REVIEW", false);
    }

    private void seedExpertData() {
        if (expertQueryRepository.count() == 0) {
            expertQueryRepository.save(ExpertQuery.builder().question("What is the ideal nutrient schedule for pomegranate flowering?").farmerName("Ravi Patil").topic("Crop Nutrition").status("ANSWERED").submittedAt(LocalDateTime.now().minusDays(4)).answeredAt(LocalDateTime.now().minusDays(3)).build());
            expertQueryRepository.save(ExpertQuery.builder().question("How do I reduce whitefly incidence in my polyhouse?").farmerName("Sneha Kale").topic("Pest Management").status("PENDING").submittedAt(LocalDateTime.now().minusDays(1)).answeredAt(null).build());
        }
        if (expertSessionRepository.count() == 0) {
            expertSessionRepository.save(ExpertSession.builder().title("Summer Water Management Clinic").description("Live session on irrigation scheduling and mulch planning.").sessionDate(LocalDateTime.now().plusDays(3)).status("SCHEDULED").attendeeCapacity(100).registeredCount(42).build());
            expertSessionRepository.save(ExpertSession.builder().title("Soil Health AMA").description("Interactive Q&A with agronomists on nutrient balancing.").sessionDate(LocalDateTime.now().plusDays(8)).status("SCHEDULED").attendeeCapacity(75).registeredCount(31).build());
        }
    }

    private void seedCommunity() {
        if (discussionTopicRepository.count() == 0) {
            discussionTopicRepository.save(DiscussionTopic.builder().title("Best mulching methods for summer heat").excerpt("Farmers share low-cost mulching techniques for moisture retention.").contentBody(buildDetailedDiscussionBody("Best mulching methods for summer heat", "Water Management", "Farmers share low-cost mulching techniques for moisture retention.")).category("Water Management").authorName("Asha Kulkarni").status("ACTIVE").replyCount(12).viewCount(184).build());
            discussionTopicRepository.save(DiscussionTopic.builder().title("Which millet varieties perform best in dryland conditions?").excerpt("Open discussion on resilient millet varieties and input choices.").contentBody(buildDetailedDiscussionBody("Which millet varieties perform best in dryland conditions?", "Crop Planning", "Open discussion on resilient millet varieties and input choices.")).category("Crop Planning").authorName("Ramesh Jadhav").status("FLAGGED").replyCount(9).viewCount(140).build());
        }
        if (supportCampaignRepository.count() == 0) {
            supportCampaignRepository.save(SupportCampaign.builder().title("Support Smallholder Irrigation Kits").summary("Help low-income farmers adopt water-saving irrigation infrastructure.").targetAmount(500000).raisedAmount(315000).status("ACTIVE").beneficiaries(64).build());
            supportCampaignRepository.save(SupportCampaign.builder().title("Seed Bank for Climate Resilience").summary("Build a local seed reserve for climate-resilient crops across villages.").targetAmount(300000).raisedAmount(184000).status("ACTIVE").beneficiaries(38).build());
        }
    }

    private void normalizeExistingRecords() {
        syncInitiativeParticipantCounts();

        learningResourceRepository.findAll().forEach(resource -> {
            if (resource.getStatus() == null || resource.getStatus().isBlank()) {
                resource.setStatus("PUBLISHED");
            }
            if (resource.getContentBody() == null || resource.getContentBody().isBlank()) {
                resource.setContentBody(resource.getDescription());
            }
            if (resource.getType() == null || !resource.getType().equalsIgnoreCase("Article")) {
                resource.setType("Article");
            }
            if ("Agri Futures Podcast".equalsIgnoreCase(resource.getTitle())) {
                resource.setTitle("Market Price Decision Guide");
                resource.setAuthorName("Meera Nair");
                resource.setDescription("Article guide for reading local price movement before harvest and sale decisions.");
            }
            if ("Climate-Smart Farming Handbook".equalsIgnoreCase(resource.getTitle())) {
                resource.setTitle("Climate-Smart Farming Guide");
            }
            if (resource.getResourceUrl() == null || resource.getResourceUrl().contains("example.com")) {
                resource.setResourceUrl("/resources/" + slug(resource.getTitle()));
            }
            learningResourceRepository.save(resource);
        });

        discussionTopicRepository.findAll().forEach(topic -> {
            if (topic.getStatus() == null || topic.getStatus().isBlank()) {
                topic.setStatus("ACTIVE");
            }
            if (requiresDetailedDiscussionBody(topic)) {
                topic.setContentBody(buildDetailedDiscussionBody(topic.getTitle(), topic.getCategory(), topic.getExcerpt()));
            }
            discussionTopicRepository.save(topic);
        });

        expertQueryRepository.findAll().forEach(query -> {
            if ("ANSWERED".equalsIgnoreCase(query.getStatus()) && (query.getAnswerBody() == null || query.getAnswerBody().isBlank())) {
                query.setAnswerBody(buildDefaultExpertAnswer(query.getQuestion(), query.getTopic()));
                if (query.getAnsweredAt() == null) {
                    query.setAnsweredAt(LocalDateTime.now().minusDays(1));
                }
                expertQueryRepository.save(query);
            }
        });
    }

    private void syncInitiativeParticipantCounts() {
        initiativeRepository.findAll().forEach(initiative -> {
            int liveCount = (int) initiativeParticipantRepository.countByInitiative_Id(initiative.getId());
            if (initiative.getParticipantCount() != liveCount) {
                initiative.setParticipantCount(liveCount);
                initiativeRepository.save(initiative);
            }
        });
    }

    private void upsertUser(String email, String fullName, String phone, String password, Role role, String location, String bio) {
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email).orElseGet(UserAccount::new);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setLocation(location);
        user.setBio(bio);
        userAccountRepository.save(user);
    }

    private void ensureInitiativeParticipant(String initiativeTitle, String email, LocalDateTime joinedAt) {
        Initiative initiative = initiativeRepository.findAll().stream()
                .filter(item -> item.getTitle().equalsIgnoreCase(initiativeTitle))
                .findFirst()
                .orElse(null);
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email).orElse(null);

        if (initiative == null || user == null) {
            return;
        }

        if (initiativeParticipantRepository.existsByInitiative_IdAndUser_Id(initiative.getId(), user.getId())) {
            return;
        }

        initiativeParticipantRepository.save(InitiativeParticipant.builder()
                .initiative(initiative)
                .user(user)
                .joinedAt(joinedAt)
                .build());
    }

    private void ensureResource(String title, String topic, String authorName, String description, String contentBody, String resourceUrl, String status, boolean featured) {
        LearningResource resource = learningResourceRepository.findAll().stream()
                .filter(item -> item.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElseGet(LearningResource::new);
        resource.setTitle(title);
        resource.setType("Article");
        resource.setTopic(topic);
        resource.setAuthorName(authorName);
        resource.setDescription(description);
        resource.setContentBody(contentBody);
        resource.setResourceUrl(resourceUrl);
        resource.setStatus(status);
        resource.setFeatured(featured);
        learningResourceRepository.save(resource);
    }

    private String slug(String value) {
        return value == null
                ? "article-guide"
                : value.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private boolean requiresDetailedDiscussionBody(DiscussionTopic topic) {
        if (topic.getContentBody() == null || topic.getContentBody().isBlank()) {
            return true;
        }
        String body = topic.getContentBody().trim();
        String excerpt = topic.getExcerpt() == null ? "" : topic.getExcerpt().trim();
        return body.length() < 180 || (!excerpt.isBlank() && body.equalsIgnoreCase(excerpt));
    }

    private String buildDetailedDiscussionBody(String title, String category, String excerpt) {
        if ("Best mulching methods for summer heat".equalsIgnoreCase(title)) {
            return """
                    Farmers in this discussion are comparing practical mulching options for peak summer conditions, especially in vegetable plots and fruit orchards where moisture loss becomes severe after midday. Several growers shared that sugarcane trash mulch is the easiest low-cost option when local residue is available, because it reduces direct heat on the root zone and slows surface drying without requiring extra infrastructure.

                    Another group of farmers reported that dry straw mulch works well when it is applied in a thick and even layer after irrigation. They noted that the mulch performs best when combined with drip irrigation, because water reaches the root zone directly while the top layer stays cooler for longer. A few members also mentioned that thin mulch layers fail quickly under strong winds, so they recommended weighing the mulch down with light soil at the edges of the bed.

                    Farmers who tried black plastic mulch said weed suppression improved significantly and fruit cleanliness was better, but the cost was higher and installation needed more planning. The main recommendation from the discussion is to choose mulch based on crop value, local availability, labor capacity, and irrigation method. Members are also asking for field-level comparisons of mulch thickness, cost per acre, and impact on soil temperature before the next summer season begins.
                    """;
        }

        if ("Which millet varieties perform best in dryland conditions?".equalsIgnoreCase(title)) {
            return """
                    This thread focuses on millet varieties that remain stable under low-rainfall conditions and still give acceptable grain quality for market sale. Farmers from semi-arid regions shared that early-duration varieties tend to perform better when monsoon onset is uncertain, because the crop can complete its critical stages before prolonged dry spells begin.

                    Some growers recommended finger millet varieties that establish quickly and tolerate intermittent moisture stress, provided that sowing is done with timely pre-monsoon soil preparation. Others shared experience with bajra types that respond well to line sowing, lower seed rate, and one early weeding operation. A repeated point in the discussion is that dryland success depends not only on the variety but also on conserving soil moisture through residue retention, broad-bed and furrow layouts, and careful nutrient placement at sowing.

                    Farmers are comparing which varieties offer the best balance between grain yield, fodder value, and market demand. The detailed follow-up questions in this discussion ask for region-specific seed sources, sowing windows, fertilizer schedules, and observations on pest incidence when rainfall remains below normal for most of the season.
                    """;
        }

        String safeExcerpt = excerpt == null || excerpt.isBlank()
                ? "Community members are sharing field experience and practical recommendations."
                : excerpt.trim();

        return safeExcerpt + """

                This discussion has been expanded in the moderation system so admins can review more than a one-line summary. The detailed body is intended to capture what farmers are trying in the field, which local constraints are affecting their decisions, and what follow-up questions still need community input.

                The current conversation includes practical observations, on-ground experiences, and requests for crop-specific guidance related to this topic. Admins can continue editing the discussion body to reflect live updates from the platform and keep the moderation view meaningful for detailed review.
                """;
    }

    private String buildDefaultExpertAnswer(String question, String topic) {
        return "Based on the " + topic + " query, start with a field-level check before changing inputs. Review crop stage, irrigation condition, recent weather, and visible symptoms, then apply the recommendation in a small section first. If the response is positive, scale it across the plot and keep notes so the farmer can compare results during the next visit.";
    }
}
