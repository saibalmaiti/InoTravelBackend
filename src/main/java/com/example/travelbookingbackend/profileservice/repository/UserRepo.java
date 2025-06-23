package com.example.travelbookingbackend.profileservice.repository;

import com.example.travelbookingbackend.profileservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User, String> {
}
