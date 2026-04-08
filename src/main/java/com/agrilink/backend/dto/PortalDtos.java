package com.agrilink.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PortalDtos {

    public record ResourceRequest(
            @NotBlank String title,
            @NotBlank String type,
            @NotBlank String topic,
            @NotBlank @Size(min = 20, max = 1500) String description,
            @NotBlank @Size(min = 50, max = 10000) String contentBody,
            @NotBlank String resourceUrl,
            @NotBlank String status,
            boolean featured
    ) {}

    public record SessionRequest(
            @NotBlank String title,
            @NotBlank @Size(min = 20, max = 1500) String description,
            @NotBlank String sessionDate,
            @NotNull Integer attendeeCapacity
    ) {}

    public record ExpertQueryAnswerRequest(
            @NotBlank @Size(min = 20, max = 5000) String answerBody
    ) {}

    public record DiscussionRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotBlank @Size(min = 20, max = 1400) String excerpt,
            @NotBlank @Size(min = 50, max = 8000) String contentBody,
            @NotBlank String authorName
    ) {}

    public record AdminDiscussionRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotBlank @Size(min = 50, max = 8000) String contentBody,
            @NotBlank String status
    ) {}
}
