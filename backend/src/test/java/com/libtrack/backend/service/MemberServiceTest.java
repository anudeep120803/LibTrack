
package com.libtrack.backend.service;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.MemberLookupResponse;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class MemberServiceTest {

    private UserRepository userRepository;

    private MemberService memberService;

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        memberService = new MemberService(userRepository);
    }

    // Verify successful member lookup
    @Test
    void searchMembers_returnsMatchingMembers() {

        User user = createMember();

        when(userRepository.searchUsers(
                eq("rahul"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<>(List.of(user))
        );

        List<MemberLookupResponse> result =
                memberService.searchMembers("Rahul");

        assertEquals(1, result.size());

        assertEquals(1L, result.get(0).id());

        assertEquals(
                "Rahul Kumar",
                result.get(0).fullName()
        );

        assertEquals(
                "rahul@example.com",
                result.get(0).email()
        );

        verify(userRepository).searchUsers(
                eq("rahul"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        );
    }

    // Verify search normalization
    @Test
    void searchMembers_normalizesSearchKeyword() {

        when(userRepository.searchUsers(
                eq("rahul"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<>(List.of(createMember()))
        );

        List<MemberLookupResponse> result =
                memberService.searchMembers("  RAHUL  ");

        assertEquals(1, result.size());

        verify(userRepository).searchUsers(
                eq("rahul"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        );
    }

    // Verify empty search results
    @Test
    void searchMembers_returnsEmptyListWhenNoMatches() {

        when(userRepository.searchUsers(
                eq("unknown"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<User>(List.of())
        );

        List<MemberLookupResponse> result =
                memberService.searchMembers("unknown");

        assertTrue(result.isEmpty());
    }

    // Verify that blank searches are rejected
    @Test
    void searchMembers_rejectsBlankSearch() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> memberService.searchMembers("   ")
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(userRepository);
    }

    // Verify that short searches are rejected
    @Test
    void searchMembers_rejectsShortSearch() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> memberService.searchMembers("a")
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(userRepository);
    }

    // Verify that null searches are rejected
    @Test
    void searchMembers_rejectsNullSearch() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> memberService.searchMembers(null)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(userRepository);
    }

    // Verify maximum search length
    @Test
    void searchMembers_rejectsLongSearch() {

        String longSearch = "a".repeat(255);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> memberService.searchMembers(longSearch)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(userRepository);
    }

    // Verify that lookup results are limited
    @Test
    void searchMembers_limitsResultsToTwenty() {

        when(userRepository.searchUsers(
                anyString(),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<User>(List.of())
        );

        memberService.searchMembers("rahul");

        verify(userRepository).searchUsers(
                eq("rahul"),
                eq("MEMBER"),
                eq(true),
                argThat(pageable ->
                        pageable.getPageNumber() == 0
                        && pageable.getPageSize() == 20
                )
        );
    }

    // Verify that only enabled members are requested
    @Test
    void searchMembers_requestsOnlyEnabledMemberAccounts() {

        when(userRepository.searchUsers(
                anyString(),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<User>(List.of())
        );

        memberService.searchMembers("kumar");

        verify(userRepository).searchUsers(
                eq("kumar"),
                eq("MEMBER"),
                eq(true),
                any(Pageable.class)
        );
    }

    // Create a sample member for testing
    private User createMember() {

        User user = new User();

        user.setId(1L);

        user.setFullName("Rahul Kumar");

        user.setEmail("rahul@example.com");

        user.setEnabled(true);

        return user;
    }
}