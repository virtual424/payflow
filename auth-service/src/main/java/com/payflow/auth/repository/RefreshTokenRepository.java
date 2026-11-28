package com.payflow.auth.repository;

import com.payflow.auth.entity.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	@EntityGraph(attributePaths = { "user", "user.roles" })
	Optional<RefreshToken> findByTokenHash(String tokenHash);

	@Modifying(flushAutomatically = true)
	@Query("update RefreshToken t set t.revoked = true where t.id = :id and t.revoked = false")
	int revokeIfActive(Long id);

	@Modifying(flushAutomatically = true)
	@Query("update RefreshToken t set t.revoked = true where t.familyId = :familyId and t.revoked = false")
	int revokeFamily(UUID familyId);

	@Modifying
	long deleteByExpiresAtBefore(Instant cutoff);
}
