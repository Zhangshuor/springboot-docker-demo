package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.BusinessException;
import com.example.demo.common.Result;
import com.example.demo.dto.BookDTO;
import com.example.demo.dto.BookSaveRequest;
import com.example.demo.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

@Tag(name = "图书管理", description = "图书 CRUD 示例接口")
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "根据ID查询图书")
    @GetMapping("/{id}")
    public Result<BookDTO> getById(
            @Parameter(description = "图书ID") @PathVariable Long id) {
        return bookService.getById(id)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(404, "图书不存在"));
    }

    @Operation(summary = "分页查询图书列表")
    @GetMapping
    public Result<IPage<BookDTO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(bookService.page(pageNum, pageSize));
    }

    @Operation(summary = "新增图书")
    @PostMapping
    public Result<BookDTO> save(@Valid @RequestBody BookSaveRequest request) {
        return Result.ok(bookService.save(request));
    }

    @Operation(summary = "根据ID更新图书")
    @PutMapping("/{id}")
    public Result<BookDTO> update(
            @Parameter(description = "图书ID") @PathVariable Long id,
            @Valid @RequestBody BookSaveRequest request) {
        Optional<BookDTO> updated = bookService.update(id, request);
        if (updated.isEmpty()) {
            throw new BusinessException(404, "图书不存在");
        }
        return Result.ok(updated.get());
    }

    @Operation(summary = "根据ID删除图书")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "图书ID") @PathVariable Long id) {
        if (!bookService.deleteById(id)) {
            throw new BusinessException(404, "图书不存在");
        }
        return Result.ok(null);
    }
}
