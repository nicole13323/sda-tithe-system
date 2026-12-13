package com.sda.tithe.service;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.exception.ApiException;
import com.sda.tithe.model.*;
import com.sda.tithe.repository.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.security.JwtService;
import com.sda.tithe.util.Phones;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final MemberRepository members;
    private final ChurchRepository churches;
    private final TitheManagerRepository managers;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(MemberRepository members, ChurchRepository churches, TitheManagerRepository managers,
                       PasswordEncoder encoder, JwtService jwt) {
        this.members = members; this.churches = churches; this.managers = managers;
        this.encoder = encoder; this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest req) {
        String id = req.identifier().trim();
        return switch (req.role().toUpperCase()) {
            case "MEMBER" -> {
                Member m = (id.contains("@")
                        ? members.findByEmailIgnoreCase(id)
                        : members.findByPhone(Phones.isValid(id) ? Phones.normalize(id) : id))
                        .orElseThrow(this::invalid);
                check(req.password(), m.getPasswordHash());
                yield token("MEMBER", m.getId(), m.getFullName(), m.getPreferredLanguage());
            }
            case "CHURCH" -> {
                Church c = churches.findByNameIgnoreCase(id).orElseThrow(this::invalid);
                check(req.password(), c.getPasswordHash());
                yield token("CHURCH", c.getId(), c.getName(), null);
            }
            case "MANAGER" -> {
                TitheManager m = managers.findByNameIgnoreCase(id).orElseThrow(this::invalid);
                check(req.password(), m.getPasswordHash());
                yield token("MANAGER", m.getId(), m.getName(), null);
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_INVALID");
        };
    }

    private LoginResponse token(String role, Long id, String name, String lang) {
        String t = jwt.generate(new AuthUser(id, role, name));
        return new LoginResponse(t, role, id, name, lang);
    }

    private void check(String raw, String hash) {
        if (!encoder.matches(raw, hash)) throw invalid();
    }

    private ApiException invalid() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
    }
}
