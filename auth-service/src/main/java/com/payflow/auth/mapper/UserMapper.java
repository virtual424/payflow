package com.payflow.auth.mapper;

import com.payflow.auth.dto.UserResponse;
import com.payflow.auth.entity.Role;
import com.payflow.auth.entity.User;
import com.payflow.common.security.RoleName;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
	UserResponse toResponse(User user);

	default RoleName toRoleName(Role role) {
		return role.getName();
	}
}
