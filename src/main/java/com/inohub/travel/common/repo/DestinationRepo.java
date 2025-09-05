package com.inohub.travel.common.repo;

import com.inohub.travel.common.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DestinationRepo extends JpaRepository<Destination, Long> {
    Optional<Destination> findByNameIgnoreCaseAndStateIgnoreCase(String name, String state);

    @Query("""
    select d from Destination d
    where lower(d.name) like lower(concat('%', :area, '%'))
       or lower(d.state) like lower(concat('%', :area, '%'))
""")
    List<Destination> searchByNameOrState(@Param("area") String area);

}
