package com.libtrack.backend.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.MemberLookupResponse;
import com.libtrack.backend.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final UserRepository userRepository;

    public MemberService(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // Search enabled member accounts
    public List<MemberLookupResponse> searchMembers(
            String search) {

        String keyword = search == null
                ? ""
                : search.trim()
                        .toLowerCase(Locale.ROOT);

        if (keyword.length() < 2
                || keyword.length() > 254) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search must contain between 2 and 254 characters"
            );
        }

        // Limit the number of matching records
        Pageable pageable = PageRequest.of(
                0,
                20,
                Sort.by("fullName")
                    .and(Sort.by("id"))
        );

        return userRepository.searchUsers(
                keyword,
                "MEMBER",
                true,
                pageable
        )
        .getContent()
        .stream()
        .map(user -> new MemberLookupResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        ))
        .toList();
    }
}