package com.library.repository;

import com.library.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, String> {

    List<Loan> findByUserIdOrderByBorrowDateDesc(String userId);

    Page<Loan> findByUserIdOrderByBorrowDateDesc(String userId, Pageable pageable);

    List<Loan> findByUserIdAndReturnDateIsNullOrderByBorrowDateDesc(String userId);

    Optional<Loan> findFirstByBookCopyIdAndUserIdAndReturnDateIsNullOrderByBorrowDateDesc(String copyId, String userId);

    long countByBookCopyId(String copyId);

    @Query("""
            select l from Loan l
            where l.userId = :userId
              and (:unreturned = false or l.returnDate is null)
              and (:start is null or l.borrowDate >= :start)
              and (:end is null or l.borrowDate <= :end)
            """)
    Page<Loan> mine(@Param("userId") String userId,
                    @Param("unreturned") boolean unreturned,
                    @Param("start") LocalDateTime start,
                    @Param("end") LocalDateTime end,
                    Pageable pageable);

    @Query("""
            select l from Loan l
            where (:keyword is null or :keyword = ''
               or l.userId in (select u.id from User u where u.name like concat('%', :keyword, '%')))
               and (:overdue = false or (l.returnDate is null and l.dueDate < :now))
               and (:start is null or l.borrowDate >= :start)
               and (:end is null or l.borrowDate <= :end)
            """)
    Page<Loan> search(@Param("keyword") String keyword,
                      @Param("overdue") boolean overdue,
                      @Param("start") LocalDateTime start,
                      @Param("end") LocalDateTime end,
                      @Param("now") LocalDateTime now,
                      Pageable pageable);
}
