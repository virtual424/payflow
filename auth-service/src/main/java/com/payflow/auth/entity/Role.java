package com.payflow.auth.entity;

import com.payflow.common.security.RoleName;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "roles")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role {

	@Id
	private Short id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, unique = true, length = 20)
	private RoleName name;

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Role other && name == other.getName());
	}

	@Override
	public int hashCode() {
		return name.hashCode();
	}
}
