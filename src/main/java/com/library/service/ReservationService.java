package com.library.service;

import com.library.common.BusinessException;
import com.library.dto.ReservationDto;
import com.library.entity.Book;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private static final String WAITING = "WAITING";
    private static final String NOTIFIED = "NOTIFIED";
    private static final String CANCELLED = "CANCELLED";

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReservationDto create(String userId, String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BusinessException(404, 3001, "图书不存在"));
        if (!"正常".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "该图书已废弃");
        }
        if (book.getStock() != null && book.getStock() > 0) {
            throw new BusinessException(409, 3002, "当前有可借副本，无需预约");
        }
        if (reservationRepository.existsByBookIdAndUserIdAndStatusIn(bookId, userId, List.of(WAITING, NOTIFIED))) {
            throw new BusinessException(409, 3002, "你已经预约过这本书");
        }
        Reservation reservation = new Reservation();
        reservation.setBookId(bookId);
        reservation.setUserId(userId);
        reservation.setStatus(WAITING);
        reservation = reservationRepository.save(reservation);
        return toDto(reservation);
    }

    public List<ReservationDto> mine(String userId) {
        return reservationRepository.findByUserIdOrderByCreateTimeDesc(userId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public void cancel(String userId, String id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, 3001, "预约不存在"));
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(403, 2002, "不能取消他人的预约");
        }
        if (CANCELLED.equals(reservation.getStatus()) || "FULFILLED".equals(reservation.getStatus())) {
            throw new BusinessException(409, 3002, "该预约已结束");
        }
        reservation.setStatus(CANCELLED);
        reservationRepository.save(reservation);
    }

    /** 有可借副本时，把消息推送给所有等待该书的用户。 */
    @Transactional
    public void notifyIfAvailable(Book book) {
        if (book == null || book.getStock() == null || book.getStock() <= 0) {
            return;
        }
        for (Reservation reservation : reservationRepository.findByBookIdAndStatusOrderByCreateTimeAsc(book.getId(), WAITING)) {
            reservation.setStatus(NOTIFIED);
            reservation.setNotifyTime(LocalDateTime.now().withNano(0));
            reservationRepository.save(reservation);
            notificationService.create(reservation.getUserId(),
                    "预约图书到馆",
                    "你预约的《" + book.getTitle() + "》现在有可借副本，请尽快借阅。",
                    "RESERVATION",
                    reservation.getId());
        }
    }

    private ReservationDto toDto(Reservation reservation) {
        Book book = bookRepository.findById(reservation.getBookId()).orElse(null);
        User user = userRepository.findById(reservation.getUserId()).orElse(null);
        return new ReservationDto(reservation.getId(), reservation.getBookId(),
                book == null ? null : book.getTitle(), reservation.getUserId(),
                user == null ? null : user.getName(), reservation.getStatus(),
                reservation.getCreateTime(), reservation.getNotifyTime());
    }
}
