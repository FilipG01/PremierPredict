package com.premierpredict.backend.service;

import com.premierpredict.backend.dto.ParticipantResponse;
import com.premierpredict.backend.model.MembershipStatus;
import com.premierpredict.backend.model.User;
import com.premierpredict.backend.model.UserRole;
import com.premierpredict.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ParticipantManagementService {

    private final UserRepository userRepository;

    public ParticipantManagementService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ParticipantResponse> getParticipants() {

        return userRepository
                .findByRoleOrderByCreatedAtDesc(UserRole.PARTICIPANT)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ParticipantResponse updateMembershipStatus(
            Long id,
            MembershipStatus status
    ) {

        User participant = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Participant not found"
                ));

        // The adminstrator account cannot be modified.
        if (participant.getRole() != UserRole.PARTICIPANT) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator accounts cannot be modified"
            );
        }

        // Accounts cannot be returned to pending status.
        if (status != MembershipStatus.ACTIVE
                && status != MembershipStatus.INACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid membership status"
            );
        }

        participant.setMembershipStatus(status);

        userRepository.save(participant);

        return toResponse(participant);
    }

    private ParticipantResponse toResponse(User user) {

        return new ParticipantResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getMembershipStatus(),
                user.getCreatedAt()
        );
    }
}