package com.sda.tithe.controller;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.service.TitheService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tithes")
public class TitheController {
    private final TitheService service;
    public TitheController(TitheService service) { this.service = service; }

    @PostMapping("/pay") @ResponseStatus(HttpStatus.CREATED)
    public TitheDto pay(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody TithePayRequest req) { return service.pay(u, req); }

    @PostMapping("/cash") @ResponseStatus(HttpStatus.CREATED)
    public TitheDto cash(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody CashRequest req) { return service.recordCash(u, req); }

    @PostMapping("/manager") @ResponseStatus(HttpStatus.CREATED)
    public TitheDto managerOwn(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody TithePayRequest req) { return service.payManagerTithe(u, req); }

    @GetMapping("/my")
    public List<TitheDto> my(@AuthenticationPrincipal AuthUser u) { return service.my(u); }

    @GetMapping("/church")
    public List<TitheDto> church(@AuthenticationPrincipal AuthUser u, @RequestParam(required = false) String period) {
        return service.forChurch(u, period);
    }

    @GetMapping("/all")
    public List<TitheDto> all(@RequestParam(required = false) String period) { return service.all(period); }

    @GetMapping("/{id}/receipt")
    public ReceiptDto receipt(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { return service.receipt(u, id); }
}
