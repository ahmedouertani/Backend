package com.codeWithProjects.ecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.UserRole;

public interface UserRepository extends JpaRepository<User, Long>{


    Optional<User> findFirstByEmail(String email);
    User findByEmail(String email);


    User findByRole(UserRole userRole); // pour l'admin par exemple

    List<User> findAllByRole(UserRole role); 
}
