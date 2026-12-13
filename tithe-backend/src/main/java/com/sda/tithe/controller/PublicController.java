package com.sda.tithe.controller;

import com.sda.tithe.dto.Dtos.ChurchOption;
import com.sda.tithe.service.ChurchService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final ChurchService churches;
    public PublicController(ChurchService churches) { this.churches = churches; }

    /** Church dropdown for the member registration form. */
    @GetMapping("/churches")
    public List<ChurchOption> churches() { return churches.options(); }
}
