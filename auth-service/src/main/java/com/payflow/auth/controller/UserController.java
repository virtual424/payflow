package com.payflow.auth.controller;

import com.payflow.auth.dto.UserResponse;
import com.payflow.auth.entity.UserStatus;
import com.payflow.auth.security.AuthUser;
import com.payflow.auth.service.UserService;
import com.payflow.common.security.RoleName;
import com.payflow.common.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping("/me")
	public UserResponse me(@AuthenticationPrincipal AuthUser me) { // the principal set by the JWT filter
		return userService.getById(me.userId());
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPPORT')") // method security, SpEL expression
	public PageResponse<UserResponse> list(
		@RequestParam(required = false) UserStatus status,
		@RequestParam(required = false) RoleName role,
		@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
	) {
		return userService.search(status, role, pageable);
	}
}
