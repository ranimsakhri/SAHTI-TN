package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.ConversationDto;
import tn.sahti.backend.dto.MessageDto;
import tn.sahti.backend.dto.SendMessageRequest;
import tn.sahti.backend.service.MessagerieService;

import java.util.List;

/** BF17 : messagerie privée. Utilisée par le client (mobile) et par le professionnel (web). */
@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLIENT', 'NUTRITIONNISTE', 'COACH')")
public class ConversationController {

    private final MessagerieService messagerieService;

    @GetMapping
    public List<ConversationDto> conversations(Authentication authentication) {
        return messagerieService.conversations(authentication);
    }

    @GetMapping("/{id}/messages")
    public List<MessageDto> messages(Authentication authentication, @PathVariable Long id) {
        return messagerieService.messages(authentication, id);
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto envoyer(Authentication authentication, @PathVariable Long id,
                              @Valid @RequestBody SendMessageRequest request) {
        return messagerieService.envoyer(authentication, id, request);
    }
}
