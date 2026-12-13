package com.sda.tithe.controller;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.service.AuthService;
import com.sda.tithe.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final MemberService members;

    public AuthController(AuthService auth, MemberService members) { this.auth = auth; this.members = members; }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) { return auth.login(req); }

    @PostMapping("/register-member")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberDto register(@Valid @RequestBody MemberRequest req) { return members.create(null, req); }
}
