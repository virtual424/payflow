package com.payflow.auth.security;

import java.time.Instant;

public record IssuedAccessToken(String value, String jti, Instant expiresAt) {}
