package com.agrilink.backend.service;

import com.agrilink.backend.domain.ContactMessage;
import com.agrilink.backend.dto.AuthDtos.ContactRequest;
import com.agrilink.backend.repository.ContactMessageRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMessageRepository contactMessageRepository;

    public Map<String, Object> submit(ContactRequest request) {
        ContactMessage message = ContactMessage.builder()
                .name(request.name().trim())
                .email(request.email().trim().toLowerCase())
                .phone(request.phone())
                .subject(request.subject().trim())
                .message(request.message().trim())
                .status("NEW")
                .build();

        contactMessageRepository.save(message);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Your message has been received. We'll get back to you shortly.");
        response.put("ticketId", message.getId());
        return response;
    }
}
