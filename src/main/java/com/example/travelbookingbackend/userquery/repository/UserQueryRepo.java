package com.example.travelbookingbackend.userquery.repository;

import com.example.travelbookingbackend.common.enums.QueryStatus;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserQueryRepo extends JpaRepository<UserQuery, Long> {
    Optional<UserQuery> findByEmailAndStatus(String email, QueryStatus status);
    Optional<UserQuery> findByPhoneAndStatus(String phone, QueryStatus status);
    Page<UserQuery> findByUser_Uid(String uid, Pageable pageable);
    Page<UserQuery> findByUser_UidAndStatus(String uid, QueryStatus status, Pageable pageable);

}
