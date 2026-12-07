
package com.libtrack.backend.security;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.libtrack.backend.dto.response.MemberLookupResponse;
import com.libtrack.backend.service.MemberService;

import static org.mockito.Mockito.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MemberSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    // Administrators can search members
    @Test
    void searchMembers_allowsAdministrator()
            throws Exception {

        when(memberService.searchMembers("rahul"))
                .thenReturn(sampleMembers());

        mockMvc.perform(
                get("/api/v1/members")
                        .param("search", "rahul")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_ADMIN"
                                )
                        ))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].fullName")
                .value("Rahul Kumar"))
        .andExpect(jsonPath("$[0].email")
                .value("rahul@example.com"));

        verify(memberService).searchMembers("rahul");
    }

    // Librarians can search members
    @Test
    void searchMembers_allowsLibrarian()
            throws Exception {

        when(memberService.searchMembers("rahul"))
                .thenReturn(sampleMembers());

        mockMvc.perform(
                get("/api/v1/members")
                        .param("search", "rahul")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_LIBRARIAN"
                                )
                        ))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1));

        verify(memberService).searchMembers("rahul");
    }

    // Members cannot search other member accounts
    @Test
    void searchMembers_rejectsMember()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/members")
                        .param("search", "rahul")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_MEMBER"
                                )
                        ))
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(memberService);
    }

    // Unauthenticated requests are rejected
    @Test
    void searchMembers_rejectsUnauthenticatedRequest()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/members")
                        .param("search", "rahul")
        )
        .andExpect(status().isUnauthorized());

        verifyNoInteractions(memberService);
    }

    // Unsupported member operations are denied
    @Test
    void memberEndpoint_rejectsUnsupportedPostRequest()
            throws Exception {

        mockMvc.perform(
                post("/api/v1/members")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_ADMIN"
                                )
                        ))
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(memberService);
    }

    // Unsupported nested member endpoints are denied
    @Test
    void memberEndpoint_rejectsUnsupportedNestedPath()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/members/1")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_LIBRARIAN"
                                )
                        ))
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(memberService);
    }

    private List<MemberLookupResponse> sampleMembers() {

        return List.of(
                new MemberLookupResponse(
                        1L,
                        "Rahul Kumar",
                        "rahul@example.com"
                )
        );
    }
}
