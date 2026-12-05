package com.libtrack.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libtrack.backend.dto.response.MemberLookupResponse;
import com.libtrack.backend.service.MemberService;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(
            MemberService memberService) {

        this.memberService = memberService;
    }

    // Staff-only member lookup
    @GetMapping
    public List<MemberLookupResponse> searchMembers(

            @RequestParam(
                name = "search",
                defaultValue = ""
            )
            String search) {

        return memberService.searchMembers(search);
    }
}