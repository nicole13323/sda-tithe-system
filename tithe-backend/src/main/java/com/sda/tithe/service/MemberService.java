package com.sda.tithe.service;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.exception.ApiException;
import com.sda.tithe.model.*;
import com.sda.tithe.repository.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.util.Phones;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository members;
    private final ChurchRepository churches;
    private final PasswordEncoder encoder;

    public MemberService(MemberRepository members, ChurchRepository churches, PasswordEncoder encoder) {
        this.members = members; this.churches = churches; this.encoder = encoder;
    }

    public static MemberDto toDto(Member m) {
        return new MemberDto(m.getId(), m.getFullName(), m.getPhone(), m.getEmail(),
                m.getChurch().getId(), m.getChurch().getName(), m.getPreferredLanguage());
    }

    @Transactional(readOnly = true)
    public List<MemberDto> list(AuthUser user) {
        List<Member> list = user.role().equals("CHURCH")
                ? members.findByChurchIdOrderByFullNameAsc(user.id())
                : members.findAll();
        return list.stream().map(MemberService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public MemberDto get(AuthUser user, Long id) {
        return toDto(load(user, id));
    }

    /** user == null means public self-registration. */
    @Transactional
    public MemberDto create(AuthUser user, MemberRequest req) {
        if (req.password() == null || req.password().isBlank())
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_REQUIRED");

        Long churchId = (user != null && user.role().equals("CHURCH")) ? user.id() : req.churchId();
        if (churchId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "CHURCH_REQUIRED");
        Church church = churches.findById(churchId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CHURCH_NOT_FOUND"));

        String phone = Phones.normalize(req.phone());
        String email = blankToNull(req.email());
        if (members.existsByPhone(phone)) throw new ApiException(HttpStatus.CONFLICT, "PHONE_EXISTS");
        if (email != null && members.existsByEmailIgnoreCase(email))
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS");

        Member m = new Member();
        m.setFullName(req.fullName().trim());
        m.setPhone(phone);
        m.setEmail(email);
        m.setPasswordHash(encoder.encode(req.password()));
        m.setPreferredLanguage(req.preferredLanguage() == null ? "en" : req.preferredLanguage());
        m.setChurch(church);
        return toDto(members.save(m));
    }

    @Transactional
    public MemberDto update(AuthUser user, Long id, MemberRequest req) {
        Member m = load(user, id);

        String phone = Phones.normalize(req.phone());
        if (!phone.equals(m.getPhone()) && members.existsByPhone(phone))
            throw new ApiException(HttpStatus.CONFLICT, "PHONE_EXISTS");
        String email = blankToNull(req.email());
        if (email != null && !email.equalsIgnoreCase(m.getEmail()) && members.existsByEmailIgnoreCase(email))
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS");

        m.setFullName(req.fullName().trim());
        m.setPhone(phone);
        m.setEmail(email);
        if (req.preferredLanguage() != null) m.setPreferredLanguage(req.preferredLanguage());
        if (req.password() != null && !req.password().isBlank())
            m.setPasswordHash(encoder.encode(req.password()));
        if (user.role().equals("MANAGER") && req.churchId() != null) {
            m.setChurch(churches.findById(req.churchId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CHURCH_NOT_FOUND")));
        }
        return toDto(members.save(m));
    }

    @Transactional
    public void delete(AuthUser user, Long id) {
        members.delete(load(user, id));   // fails with 409 DATA_CONFLICT if the member has tithes
        members.flush();
    }

    /** Loads a member and checks the caller is allowed to touch it. */
    private Member load(AuthUser user, Long id) {
        Member m = members.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND"));
        if (user.role().equals("CHURCH") && !m.getChurch().getId().equals(user.id()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        return m;
    }

    private static String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
}
