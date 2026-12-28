package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.services.SessionService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/session")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionDto> findById(
            @PathVariable("id") Long id) {

        log.debug("Session lookup requested");

        return ResponseEntity.ok(
                this.sessionService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<SessionDto>> findAll() {

        log.debug("Session list requested");

        return ResponseEntity.ok(
                this.sessionService.findAll()
        );
    }

    @PostMapping
    public ResponseEntity<SessionDto> create(
            @Valid @RequestBody SessionDto sessionDto) {

        log.info("Session creation requested");

        return ResponseEntity.ok(
                this.sessionService.create(sessionDto)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionDto> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody SessionDto sessionDto) {

        log.info("Session update requested");

        return ResponseEntity.ok(
                this.sessionService.update(id, sessionDto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        log.info("Session deletion requested");

        this.sessionService.delete(id);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/participate/{userId}")
    public ResponseEntity<Void> participate(
            @PathVariable("id") Long id,
            @PathVariable("userId") Long userId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        log.debug("Session participation requested");

        this.sessionService.participate(
                id,
                userId,
                getAuthenticatedUserId(userDetails)
        );

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/participate/{userId}")
    public ResponseEntity<Void> noLongerParticipate(
            @PathVariable("id") Long id,
            @PathVariable("userId") Long userId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        log.debug("Session participation cancellation requested");

        this.sessionService.noLongerParticipate(
                id,
                userId,
                getAuthenticatedUserId(userDetails)
        );

        return ResponseEntity.ok().build();
    }

    private Long getAuthenticatedUserId(UserDetailsImpl userDetails) {
        return userDetails != null
                ? userDetails.getId()
                : null;
    }
}
