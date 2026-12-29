package com.example.CarRental.app;



import com.example.CarRental.domain.CarType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    @Query("""
        select r from ReservationEntity r
        where r.carType = :type and r.startAt < :end and r.endAt > :start""")
    List<ReservationEntity> findOverlapping(@Param("type") CarType type,
                                            @Param("start") Instant start, @Param("end") Instant end);
}
