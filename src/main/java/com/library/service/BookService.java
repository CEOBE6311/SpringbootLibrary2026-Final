package com.library.service;

import com.library.common.BusinessException;
import com.library.common.PageResult;
import com.library.dto.BookDto;
import com.library.dto.BookImageDto;
import com.library.dto.BookRequest;
import com.library.dto.CopyDto;
import com.library.entity.Book;
import com.library.entity.BookCopy;
import com.library.entity.BookImage;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookImageRepository;
import com.library.repository.BookRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BookImageRepository bookImageRepository;
    private final StorageService storageService;
    private final ReservationService reservationService;

    public BookService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       BookImageRepository bookImageRepository,
                       StorageService storageService,
                       ReservationService reservationService) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.bookImageRepository = bookImageRepository;
        this.storageService = storageService;
        this.reservationService = reservationService;
    }

    public PageResult<BookDto> page(String keyword, String type, String status, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        Specification<Book> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                        cb.like(root.get("title"), like),
                        cb.like(root.get("author"), like),
                        cb.like(root.get("type"), like),
                        cb.like(root.get("publisher"), like),
                        cb.like(root.get("tags"), like),
                        cb.like(root.get("location"), like),
                        cb.like(root.get("introduction"), like)
                ));
            }
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(root.get("type"), type.trim()));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status.trim()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Book> result = bookRepository.findAll(spec,
                PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.DESC, "createTime")));
        return PageResult.of(result, this::toDto);
    }

    public BookDto detail(String id) {
        Book book = find(id);
        return toDto(book, true);
    }

    @Transactional
    public BookDto create(BookRequest request) {
        Book book = new Book();
        apply(book, request);
        book.setStock(request.stock() == null ? 0 : Math.max(0, Math.min(999, request.stock())));
        book.setStatus("正常");
        bookRepository.save(book);
        for (int i = 0; i < book.getStock(); i++) {
            BookCopy copy = new BookCopy();
            copy.setBookId(book.getId());
            copy.setBorrowed(false);
            bookCopyRepository.save(copy);
        }
        return toDto(book, true);
    }

    @Transactional
    public BookDto update(String id, BookRequest request) {
        Book book = find(id);
        if ("已废弃".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "已废弃图书不能编辑");
        }
        apply(book, request);
        bookRepository.save(book);
        return toDto(book, true);
    }

    @Transactional
    public void discard(String id) {
        Book book = find(id);
        if ("已废弃".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "该图书已经废弃");
        }
        long borrowed = bookCopyRepository.countByBookIdAndBorrowedTrue(id);
        if (borrowed > 0) {
            throw new BusinessException(409, 3002, "存在未归还副本，不能废弃（外借 " + borrowed + " 本）");
        }
        book.setStatus("已废弃");
        bookRepository.save(book);
    }

    public List<CopyDto> copies(String bookId) {
        find(bookId);
        return bookCopyRepository.findByBookIdOrderByCreateTimeAsc(bookId)
                .stream().map(CopyDto::from).toList();
    }

    @Transactional
    public CopyDto addCopy(String bookId) {
        Book book = find(bookId);
        if (!"正常".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "已废弃图书不能新增副本");
        }
        BookCopy copy = new BookCopy();
        copy.setBookId(bookId);
        copy.setBorrowed(false);
        bookCopyRepository.save(copy);
        book.setStock((book.getStock() == null ? 0 : book.getStock()) + 1);
        bookRepository.save(book);
        reservationService.notifyIfAvailable(book);
        return CopyDto.from(copy);
    }

    @Transactional
    public void deleteCopy(String copyId) {
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new BusinessException(404, 3001, "副本不存在"));
        if (copy.isBorrowed()) {
            throw new BusinessException(409, 3002, "该副本已借出，不能删除");
        }
        Book book = find(copy.getBookId());
        if (!"正常".equals(book.getStatus())) {
            throw new BusinessException(409, 3002, "已废弃图书不能删除副本");
        }
        if (bookCopyRepository.countByBookId(book.getId()) <= 1) {
            throw new BusinessException(409, 3002, "至少要保留一个副本");
        }
        bookCopyRepository.delete(copy);
        book.setStock(Math.max(0, (book.getStock() == null ? 0 : book.getStock()) - 1));
        bookRepository.save(book);
    }

    @Transactional
    public List<BookImageDto> addImages(String bookId, MultipartFile[] files) {
        Book book = find(bookId);
        if (files == null || files.length == 0) {
            throw new BusinessException("请选择图片");
        }
        List<BookImageDto> result = new ArrayList<>();
        int sort = (int) bookImageRepository.countByBookId(bookId);
        for (MultipartFile file : files) {
            StorageService.StoredFile stored = storageService.storeImage(file, bookId);
            BookImage image = new BookImage();
            image.setBookId(bookId);
            image.setFileName(stored.fileName());
            image.setUrl(stored.url());
            image.setSortOrder(sort++);
            bookImageRepository.save(image);
            result.add(BookImageDto.from(image));
        }
        return result;
    }

    @Transactional
    public void deleteImage(String imageId) {
        BookImage image = bookImageRepository.findById(imageId)
                .orElseThrow(() -> new BusinessException(404, 3001, "图片不存在"));
        bookImageRepository.delete(image);
        storageService.deleteQuietly(image.getUrl());
    }

    /** 给 AI 服务使用：按 id 返回不含图片详情的真实图书数据。 */
    public BookDto simpleDto(String id) {
        return toDto(find(id), false);
    }

    /** 当前所有正常图书的紧凑数据，供 AI 检索/问答使用。 */
    public List<BookDto> activeBookDtos() {
        return bookRepository.findByStatusOrderByTitleAsc("正常").stream().map(this::toDto).toList();
    }

    private Book find(String id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, 3001, "图书不存在"));
    }

    private void apply(Book book, BookRequest request) {
        book.setTitle(required(request.title(), "书名", 30));
        book.setAuthor(required(request.author(), "作者", 30));
        book.setType(required(request.type(), "类型", 10));
        book.setPublisher(required(request.publisher(), "出版社", 20));
        if (request.days() == null || request.days() < 1 || request.days() > 365) {
            throw new BusinessException("还书期限为 1–365 天");
        }
        if (request.price() == null || request.price() < 0 || request.price() > 99999) {
            throw new BusinessException("价格必须在 0–99999 之间");
        }
        book.setDays(request.days());
        book.setPrice(request.price());
        book.setIntroduction(request.introduction() == null ? "" : request.introduction().trim());
        if (book.getIntroduction().length() > 512) {
            throw new BusinessException("简介不能超过 512 个字符");
        }
        book.setLocation(request.location() == null ? "" : request.location().trim());
        if (book.getLocation().length() > 100) {
            throw new BusinessException("图书位置不能超过 100 个字符");
        }
        book.setTags(request.tags() == null ? "" : request.tags().trim());
        if (book.getTags().length() > 500) {
            throw new BusinessException("标签不能超过 500 个字符");
        }
    }

    private BookDto toDto(Book book) {
        return toDto(book, false);
    }

    private BookDto toDto(Book book, boolean withImages) {
        List<BookImage> images = bookImageRepository.findByBookIdOrderBySortOrderAscCreateTimeAsc(book.getId());
        List<BookImageDto> imageDtos = withImages ? images.stream().map(BookImageDto::from).toList() : null;
        return new BookDto(book.getId(), book.getTitle(), book.getAuthor(), book.getType(),
                book.getPublisher(), book.getDays(), book.getPrice(), book.getStock(), book.getStatus(),
                book.getIntroduction(), book.getLocation(), book.getTags(), book.getCreateTime(),
                bookCopyRepository.countByBookId(book.getId()),
                bookCopyRepository.countByBookIdAndBorrowedTrue(book.getId()),
                images.isEmpty() ? null : images.get(0).getUrl(), imageDtos);
    }

    private static String required(String value, String field, int max) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            throw new BusinessException(field + "不能为空");
        }
        if (v.length() > max) {
            throw new BusinessException(field + "不能超过 " + max + " 个字符");
        }
        return v;
    }
}
