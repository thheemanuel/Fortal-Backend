package com.pvt.repository;

import org.springframework.data.repository.CrudRepository;

import com.pvt.entity.User;

public interface UserRepository extends CrudRepository<User, Integer>{
    User findByUsername(String username);
    boolean existsByUsername(String username);
}