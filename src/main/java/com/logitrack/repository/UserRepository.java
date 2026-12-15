package com.logitrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.logitrack.entities.User;
import com.logitrack.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	Optional<User> findByEmail(String email);

	List<User> findByRoleAndStatusTrueOrderByFullName(Role role);

	long countByRole(Role role);

	@Query("""
			select u from User u
			where (:role is null or u.role = :role)
			  and (:kw is null or lower(u.fullName) like :kw or lower(u.email) like :kw
			       or lower(u.companyName) like :kw or lower(u.city) like :kw)
			order by u.id
			""")
	List<User> search(@Param("role") Role role, @Param("kw") String keyword);
}
