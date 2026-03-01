package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.dto.BookDTO;
import com.example.demo.dto.BookSaveRequest;
import com.example.demo.entity.Book;
import com.example.demo.mapper.BookMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 图书服务：CRUD + Redis 缓存示例（按 ID 查询结果缓存，减轻数据库压力）
 */
@Service
public class BookService {

    private static final String CACHE_KEY_PREFIX = "book:id:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final BookMapper bookMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public BookService(BookMapper bookMapper, StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.bookMapper = bookMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 根据 ID 查询单条（带 Redis 缓存）
     * 用途：接口结果缓存，相同 ID 在 TTL 内直接走缓存，减少 DB 访问
     */
    public Optional<BookDTO> getById(Long id) {
        String cacheKey = CACHE_KEY_PREFIX + id;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            try {
                Book entity = objectMapper.readValue(cached, Book.class);
                return Optional.of(toDTO(entity));
            } catch (Exception ignored) {
                stringRedisTemplate.delete(cacheKey);
            }
        }
        Book entity = bookMapper.selectById(id);
        if (entity == null) {
            return Optional.empty();
        }
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(entity), CACHE_TTL);
        } catch (Exception ignored) { }
        return Optional.of(toDTO(entity));
    }

    public IPage<BookDTO> page(int pageNum, int pageSize) {
        Page<Book> page = new Page<>(pageNum, pageSize);
        IPage<Book> result = bookMapper.selectPage(page, null);
        return result.convert(BookService::toDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public BookDTO save(BookSaveRequest request) {
        Book entity = new Book();
        BeanUtils.copyProperties(request, entity);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        bookMapper.insert(entity);
        return toDTO(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<BookDTO> update(Long id, BookSaveRequest request) {
        Book entity = bookMapper.selectById(id);
        if (entity == null) {
            return Optional.empty();
        }
        BeanUtils.copyProperties(request, entity);
        entity.setId(id);
        entity.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(entity);
        String cacheKey = CACHE_KEY_PREFIX + id;
        stringRedisTemplate.delete(cacheKey);
        return Optional.of(toDTO(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteById(Long id) {
        int rows = bookMapper.deleteById(id);
        if (rows > 0) {
            stringRedisTemplate.delete(CACHE_KEY_PREFIX + id);
            return true;
        }
        return false;
    }

    private static BookDTO toDTO(Book e) {
        BookDTO dto = new BookDTO();
        BeanUtils.copyProperties(e, dto);
        return dto;
    }
}
