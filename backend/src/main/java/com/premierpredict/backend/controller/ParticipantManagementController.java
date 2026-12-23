package com.premierpredict.backend.controller;

import com.premierpredict.backend.dto.MembershipStatusRequest;
import com.premierpredict.backend.dto.ParticipantResponse;
import com.premierpredict.backend.service.ParticipantManagementService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/participants")
public class ParticipantManagementController {

    private final ParticipantManagementService participantService;

    public ParticipantManagementController(
            ParticipantManagementService participantService
    ) {
        this.participantService = participantService;
    }

    @GetMapping
    public List<ParticipantResponse> getParticipants() {

        return participantService.getParticipants();
    }

    @PatchMapping("/{id}/status")
    public ParticipantResponse updateMembershipStatus(
            @PathVariable Long id,
            @Valid @RequestBody MembershipStatusRequest request
    ) {

        return participantService.updateMembershipStatus(
                id,
                request.membershipStatus()
        );
    }
}