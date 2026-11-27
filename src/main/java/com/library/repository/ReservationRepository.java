package com.library.repository;

import com.library.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    List<Reservation> findByUserIdOrderByCreateTimeDesc(String userId);
    Page<Reservation> findByUserIdOrderByCreateTimeDesc(String userId, Pageable pageable);
    List<Reservation> findByBookIdAndStatusOrderByCreateTimeAsc(String bookId, String status);
    boolean existsByBookIdAndUserIdAndStatusIn(String bookId, String userId, List<String> statuses);
}
