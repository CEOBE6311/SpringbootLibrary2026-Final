package com.library.service;

import com.library.common.BusinessException;
import com.library.common.PageResult;
import com.library.dto.LoanDto;
import com.library.entity.Book;
import com.library.entity.BookCopy;
import com.library.entity.Loan;
import com.library.entity.User;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final ReservationService reservationService;

    public LoanService(LoanRepository loanRepository,
                       BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       UserRepository userRepository,
                       ReservationService reservationService) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.reservationService = reservationService;
    }

    @Transactional
    public LoanDto borrow(String userId, String bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BusinessException(404, 3001, "图书不存在"));
        if (!"正常".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "该图书已废弃");
        }
        if (book.getStock() == null || book.getStock() <= 0) {
            throw new BusinessException(409, 3002, "库存不足，暂不可借；可以预约");
        }
        BookCopy copy = bookCopyRepository.findFirstByBookIdAndBorrowedFalseOrderByCreateTimeAsc(bookId)
                .orElseThrow(() -> new BusinessException(409, 3002, "库存不足，暂不可借"));
        LocalDateTime now = LocalDateTime.now().withNano(0);
        int days = book.getDays() == null || book.getDays() <= 0 ? 30 : book.getDays();
        Loan loan = new Loan();
        loan.setBookCopyId(copy.getId());
        loan.setUserId(userId);
        loan.setBorrowDate(now);
        loan.setDueDate(now.plusDays(days));
        loan.setStatus("未还");
        loanRepository.save(loan);
        copy.setBorrowed(true);
        bookCopyRepository.save(copy);
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        return toDto(loan);
    }

    @Transactional
    public void returnBook(String userId, String copyId) {
        Loan loan = loanRepository
                .findFirstByBookCopyIdAndUserIdAndReturnDateIsNullOrderByBorrowDateDesc(copyId, userId)
                .orElseThrow(() -> new BusinessException(409, 3002, "该借阅记录不存在或已归还"));
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new BusinessException(404, 3001, "副本不存在"));
        Book book = bookRepository.findById(copy.getBookId())
                .orElseThrow(() -> new BusinessException(404, 3001, "图书不存在"));
        loan.setReturnDate(LocalDateTime.now().withNano(0));
        loan.setStatus("已还");
        loanRepository.save(loan);
        copy.setBorrowed(false);
        bookCopyRepository.save(copy);
        book.setStock((book.getStock() == null ? 0 : book.getStock()) + 1);
        bookRepository.save(book);
        reservationService.notifyIfAvailable(book);
    }

    public PageResult<LoanDto> mine(String userId, String scope, LocalDateTime start, LocalDateTime end,
                                    int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        PageRequest pageable = PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.DESC, "borrowDate"));
        Page<Loan> result = loanRepository.mine(userId, "unreturned".equals(scope), start, end, pageable);
        return PageResult.of(result, this::toDto);
    }

    public PageResult<LoanDto> search(String keyword, boolean overdue,
                                      LocalDateTime start, LocalDateTime end, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        Page<Loan> result = loanRepository.search(keyword, overdue, start, end,
                LocalDateTime.now(), PageRequest.of(safePage - 1, safeSize,
                        Sort.by(Sort.Direction.DESC, "borrowDate")));
        return PageResult.of(result, this::toDto);
    }

    private LoanDto toDto(Loan loan) {
        BookCopy copy = bookCopyRepository.findById(loan.getBookCopyId()).orElse(null);
        Book book = copy == null ? null : bookRepository.findById(copy.getBookId()).orElse(null);
        User user = userRepository.findById(loan.getUserId()).orElse(null);
        boolean overdue = loan.getReturnDate() == null && loan.getDueDate() != null
                && loan.getDueDate().isBefore(LocalDateTime.now());
        return new LoanDto(loan.getId(), loan.getBookCopyId(),
                book == null ? null : book.getId(), book == null ? null : book.getTitle(),
                loan.getUserId(), user == null ? null : user.getName(),
                loan.getBorrowDate(), loan.getDueDate(), loan.getReturnDate(),
                loan.getStatus(), overdue);
    }
}
