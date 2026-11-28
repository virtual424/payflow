package com.payflow.auth.repository;

import com.payflow.auth.entity.User;
import com.payflow.auth.entity.UserStatus;
import com.payflow.common.security.RoleName;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, UUID> {
	boolean existsByEmailIgnoreCase(String email);

	@EntityGraph(attributePaths = "roles")
	Optional<User> findWithRolesByEmailIgnoreCase(String email);

	@Query("SELECT u from User u left join fetch u.roles where u.id = :id")
	Optional<User> findWithRolesById(UUID id);

	Page<User> findByStatus(UserStatus status, Pageable pageable);

	Page<User> findByRoles_Name(RoleName role, Pageable pageable);

	Page<User> findByStatusAndRoles_Name(UserStatus status, RoleName role, Pageable pageable);
}
