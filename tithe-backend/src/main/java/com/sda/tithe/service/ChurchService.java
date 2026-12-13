package com.sda.tithe.service;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.exception.ApiException;
import com.sda.tithe.model.Church;
import com.sda.tithe.repository.ChurchRepository;
import com.sda.tithe.repository.TitheManagerRepository;
import com.sda.tithe.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChurchService {
    private final ChurchRepository churches;
    private final TitheManagerRepository managers;
    private final PasswordEncoder encoder;

    public ChurchService(ChurchRepository churches, TitheManagerRepository managers, PasswordEncoder encoder) {
        this.churches = churches; this.managers = managers; this.encoder = encoder;
    }

    private static ChurchDto toDto(Church c) {
        return new ChurchDto(c.getId(), c.getName(), c.getDistrict(), c.getSector(), c.getCreatedAt());
    }

    public List<ChurchDto> list() { return churches.findAll().stream().map(ChurchService::toDto).toList(); }

    public List<ChurchOption> options() {
        return churches.findAll().stream().map(c -> new ChurchOption(c.getId(), c.getName())).toList();
    }

    public ChurchDto get(Long id) { return toDto(find(id)); }

    @Transactional
    public ChurchDto create(AuthUser manager, ChurchRequest req) {
        if (req.password() == null || req.password().isBlank())
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_REQUIRED");
        if (churches.existsByNameIgnoreCase(req.name().trim()))
            throw new ApiException(HttpStatus.CONFLICT, "CHURCH_NAME_EXISTS");
        Church c = new Church();
        c.setName(req.name().trim());
        c.setDistrict(req.district());
        c.setSector(req.sector());
        c.setPasswordHash(encoder.encode(req.password()));
        c.setManager(managers.getReferenceById(manager.id()));
        return toDto(churches.save(c));
    }

    @Transactional
    public ChurchDto update(Long id, ChurchRequest req) {
        Church c = find(id);
        String name = req.name().trim();
        if (!name.equalsIgnoreCase(c.getName()) && churches.existsByNameIgnoreCase(name))
            throw new ApiException(HttpStatus.CONFLICT, "CHURCH_NAME_EXISTS");
        c.setName(name);
        c.setDistrict(req.district());
        c.setSector(req.sector());
        if (req.password() != null && !req.password().isBlank())
            c.setPasswordHash(encoder.encode(req.password()));
        return toDto(churches.save(c));
    }

    @Transactional
    public void delete(Long id) {
        churches.delete(find(id));   // 409 DATA_CONFLICT if it still has members/tithes
        churches.flush();
    }

    private Church find(Long id) {
        return churches.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CHURCH_NOT_FOUND"));
    }
}
