package com.inohub.travel.userquery.repository;

import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.userquery.entity.UserQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserQueryRepo extends JpaRepository<UserQuery, Long> {
    Optional<UserQuery> findByEmailAndStatus(String email, QueryStatus status);
    Optional<UserQuery> findByPhoneAndStatus(String phone, QueryStatus status);
    Page<UserQuery> findByUser_Uid(String uid, Pageable pageable);
    Page<UserQuery> findByUser_UidAndStatus(String uid, QueryStatus status, Pageable pageable);

    Page<UserQuery> findByUser_UidAndStatusAndQueryType(String userUid, QueryStatus status, QueryType queryType, Pageable pageable);

    Page<UserQuery> findByUser_UidAndQueryType(String uid, QueryType queryType, Pageable pageable);
}
