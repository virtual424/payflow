package com.payflow.auth.entity;

import com.payflow.common.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.*;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
		name = "user_roles",
		joinColumns = @JoinColumn(name = "user_id"),
		inverseJoinColumns = @JoinColumn(name = "role_id")
	)
	@BatchSize(size = 50)
	private final Set<Role> roles = new HashSet<>();

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private final List<RefreshToken> refreshTokens = new ArrayList<RefreshToken>();

	@Id
	private UUID id;

	@Version
	private Long version;

	@Column(nullable = false, length = 254)
	private String email;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Column(name = "full_name", nullable = false, length = 100)
	private String fullName;

	@Column(length = 20)
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserStatus status;

	public static User register(String email, String passwordHash, String fullName, String phone, Role role) {
		User u = new User();
		u.id = UUID.randomUUID();
		u.email = email.trim().toLowerCase(Locale.ROOT);
		u.passwordHash = passwordHash;
		u.fullName = fullName.trim();
		u.phone = phone;
		u.status = UserStatus.ACTIVE;
		u.roles.add(role);
		return u;
	}

	public boolean isActive() {
		return status == UserStatus.ACTIVE;
	}

	public void revokeAllSessions() {
		refreshTokens.clear();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof User other)) return false;
		return id != null && id.equals(other.getId());
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
