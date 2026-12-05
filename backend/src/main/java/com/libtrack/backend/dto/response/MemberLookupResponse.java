package com.libtrack.backend.dto.response;

public record MemberLookupResponse(

        Long id,
        String fullName,
        String email

) {
}