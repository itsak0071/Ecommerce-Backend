package com.ajay.ecommerce_platform.repo;

import com.ajay.ecommerce_platform.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<Users, Integer> {

    Users findByUsername(String username);

}