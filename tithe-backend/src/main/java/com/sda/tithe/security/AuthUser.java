package com.sda.tithe.security;

/** The authenticated principal extracted from the JWT. role = MEMBER | CHURCH | MANAGER */
public record AuthUser(Long id, String role, String name) {}
