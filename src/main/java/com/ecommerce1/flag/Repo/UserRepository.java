package com.ecommerce1.flag.Repo;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce1.flag.Model.User;
import com.ecommerce1.flag.Model.User.UserRole;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);
	
	Optional<User> findByEmailAndRole(String email, UserRole role);
	
	List<User> findByRole(UserRole role);
}
