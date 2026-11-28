package com.payflow.auth.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "payflow.jwt")
public record JwtProperties(
	@NotBlank String issuer,
	@NotBlank String keyId,
	@NotNull RSAPublicKey publicKey,
	@NotNull RSAPrivateKey privateKey,
	@NotNull Duration accessTokenTtl,
	@NotNull Duration refreshTokenTtl
) {}
