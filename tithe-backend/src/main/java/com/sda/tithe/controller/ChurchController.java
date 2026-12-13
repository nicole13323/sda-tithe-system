package com.sda.tithe.controller;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.service.ChurchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/churches")
public class ChurchController {
    private final ChurchService service;
    public ChurchController(ChurchService service) { this.service = service; }

    @GetMapping public List<ChurchDto> list() { return service.list(); }
    @GetMapping("/{id}") public ChurchDto get(@PathVariable Long id) { return service.get(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ChurchDto create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ChurchRequest req) {
        return service.create(user, req);
    }

    @PutMapping("/{id}")
    public ChurchDto update(@PathVariable Long id, @Valid @RequestBody ChurchRequest req) { return service.update(id, req); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
