package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "新增/更新图书请求")
public class BookSaveRequest {

    @Schema(description = "书名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "书名不能为空")
    private String title;
    @Schema(description = "作者", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "作者不能为空")
    private String author;
    @Schema(description = "ISBN")
    private String isbn;
    @Schema(description = "价格（分）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "价格不能为空")
    private Integer price;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
}
