package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.PageResult;
import com.library.dto.BookDto;
import com.library.dto.BookImageDto;
import com.library.dto.BookRequest;
import com.library.dto.CopyDto;
import com.library.service.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ApiResponse<PageResult<BookDto>> page(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String type,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(bookService.page(keyword, type, status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookDto> detail(@PathVariable String id) {
        return ApiResponse.ok(bookService.detail(id));
    }

    @PostMapping
    public ApiResponse<BookDto> create(@Valid @RequestBody BookRequest request, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok("添加成功", bookService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<BookDto> update(@PathVariable String id, @Valid @RequestBody BookRequest request,
                                       HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok("保存成功", bookService.update(id, request));
    }

    @PostMapping("/{id}/discard")
    public ApiResponse<Void> discard(@PathVariable String id, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        bookService.discard(id);
        return ApiResponse.ok("已废弃", null);
    }

    @GetMapping("/{id}/copies")
    public ApiResponse<List<CopyDto>> copies(@PathVariable String id, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok(bookService.copies(id));
    }

    @PostMapping("/{id}/copies")
    public ApiResponse<CopyDto> addCopy(@PathVariable String id, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok("新增副本成功", bookService.addCopy(id));
    }

    @DeleteMapping("/copies/{copyId}")
    public ApiResponse<Void> deleteCopy(@PathVariable String copyId, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        bookService.deleteCopy(copyId);
        return ApiResponse.ok("删除成功", null);
    }

    @PostMapping("/{id}/images")
    public ApiResponse<List<BookImageDto>> uploadImages(@PathVariable String id,
                                                         @RequestParam("files") MultipartFile[] files,
                                                         HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok("上传成功", bookService.addImages(id, files));
    }

    @DeleteMapping("/images/{imageId}")
    public ApiResponse<Void> deleteImage(@PathVariable String imageId, HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        bookService.deleteImage(imageId);
        return ApiResponse.ok("删除成功", null);
    }
}
