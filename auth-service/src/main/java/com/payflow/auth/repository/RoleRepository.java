package com.payflow.auth.repository;

import com.payflow.auth.entity.Role;
import com.payflow.common.security.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Short> {
	Optional<Role> findByName(RoleName name);
}
