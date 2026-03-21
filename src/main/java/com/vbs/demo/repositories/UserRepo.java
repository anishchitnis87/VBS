package com.vbs.demo.repositories;

import com.vbs.demo.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    User findByUsername(String username);

    User findByEmail(String email);

    List<User> findAllByRole(String role);

    List<User> findByUsernameContainingIgnoreCaseAndRole(String username, String role);
}
