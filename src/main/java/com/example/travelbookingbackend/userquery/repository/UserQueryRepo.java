package com.example.travelbookingbackend.userquery.repository;

import com.example.travelbookingbackend.common.enums.QueryStatus;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserQueryRepo extends JpaRepository<UserQuery, Long> {
    Optional<UserQuery> findByEmailAndStatus(String email, QueryStatus status);
    Optional<UserQuery> findByPhoneAndStatus(String phone, QueryStatus status);

}
