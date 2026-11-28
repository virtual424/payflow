package com.payflow.auth.service;

import com.payflow.auth.dto.UserResponse;
import com.payflow.auth.entity.User;
import com.payflow.auth.entity.UserStatus;
import com.payflow.auth.mapper.UserMapper;
import com.payflow.auth.repository.UserRepository;
import com.payflow.common.error.ResourceNotFoundException;
import com.payflow.common.security.RoleName;
import com.payflow.common.web.PageResponse;
import com.payflow.common.web.SortGuard;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

	private static final Set<String> SORTABLE = Set.of("createdAt", "email", "fullName", "status");
	private final UserRepository users;
	private final UserMapper mapper;

	public UserResponse getById(UUID id) {
		return users
			.findWithRolesById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("User", id));
	}

	public PageResponse<UserResponse> search(UserStatus status, RoleName role, Pageable pageable) {
		Pageable safe = SortGuard.whitelist(pageable, SORTABLE);
		Page<User> page;
		if (status != null && role != null) page = users.findByStatusAndRoles_Name(status, role, safe); else if (
			status != null
		) page = users.findByStatus(status, safe); else if (role != null) page =
			users.findByRoles_Name(role, safe); else page = users.findAll(safe);
		return PageResponse.from(page.map(mapper::toResponse)); // mapping touches user.getRoles();
	}
}
