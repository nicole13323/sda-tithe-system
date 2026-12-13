package com.sda.tithe.controller;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;
    public MemberController(MemberService service) { this.service = service; }

    @GetMapping public List<MemberDto> list(@AuthenticationPrincipal AuthUser u) { return service.list(u); }

    @GetMapping("/{id}") public MemberDto get(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { return service.get(u, id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public MemberDto create(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody MemberRequest req) { return service.create(u, req); }

    @PutMapping("/{id}")
    public MemberDto update(@AuthenticationPrincipal AuthUser u, @PathVariable Long id, @Valid @RequestBody MemberRequest req) {
        return service.update(u, id, req);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { service.delete(u, id); }
}
