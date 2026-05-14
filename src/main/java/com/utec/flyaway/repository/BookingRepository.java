package com.utec.flyaway.repository;

import com.utec.flyaway.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
           SELECT b FROM Booking b
           WHERE b.user.id = :userId
             AND b.flight.departureTime < :arrival
             AND b.flight.arrivalTime   > :departure
           """)
    List<Booking> findUserConflicts(@Param("userId") Long userId,
                                    @Param("departure") LocalDateTime departure,
                                    @Param("arrival") LocalDateTime arrival);
}
