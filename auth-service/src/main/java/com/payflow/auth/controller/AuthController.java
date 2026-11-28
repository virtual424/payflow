package com.payflow.auth.controller;

import com.payflow.auth.dto.*;
import com.payflow.auth.service.AuthService;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
		UserResponse created = authService.register(registerRequest);
		URI location = ServletUriComponentsBuilder
			.fromCurrentContextPath()
			.path("/api/v1/users/{id}")
			.buildAndExpand(created.id())
			.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.login(loginRequest));
	}

	@PostMapping("/refresh")
	public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.refresh(refreshRequest));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@RequestBody(required = false) LogoutRequest request) {
		authService.logout(request);
		return ResponseEntity.noContent().build();
	}
}
