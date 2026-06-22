package com.example.demo;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEnity, Long> {

//    List<ReservationEnity> findAllByStatusIs(ReservationStatus status);
//    @Query(value = "select * from reservations r where r.status = :status", nativeQuery = true)
//List<ReservationEnity> findAllByStatusIs(ReservationStatus status);
//
//    @Query(value = "select * from reservations r where r.roomId = :roomId", nativeQuery = true)
//    List<ReservationEnity> findAllByRoomId(@Param("roomId")Long roomId);
//
//    @Transactional
//    @Modifying
//    @Query("""
//            update ReservationEnity r
//            set r.userId = :userId,
//                r.roomId = :roomId,
//                r.startDate = :startDate,
//                r.endDate = :endDate,
//                r.status = :status
//            where r.id = :id
//            """)
//        int updateAllFiels(
//            @Param("id") Long id,
//            @Param("userId") Long userId,
//            @Param("roomId") Long roomId,
//            @Param("startDate") LocalDate startDate,
//            @Param("endDate") LocalDate endDate,
//            @Param("status") ReservationStatus status
//                );



    @Modifying
    @Query("""
            update ReservationEnity r
            set r.status = :status 
            where r.id = :id
            """)
    void setStatus(
            @Param("id") Long id,
            @Param("status") ReservationStatus reservationStatus
    );
}
