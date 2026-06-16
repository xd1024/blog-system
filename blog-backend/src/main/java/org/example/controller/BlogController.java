package org.example.controller;

import org.example.entity.Blog;
import org.example.repository.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/api/blog")
public class BlogController {
    @Autowired
    private BlogRepository blogRepository;

    // 1. 获取所有博客 + 按标题搜索（GET 请求）
    @GetMapping
    public Map<String, Object> getAllBlogs(@RequestParam(required = false) String title) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Blog> blogList;
            if (title != null && !title.isEmpty()) {
                blogList = blogRepository.findAll().stream()
                        .filter(blog -> blog.getTitle().contains(title))
                        .collect(Collectors.toList());
            } else {
                blogList = blogRepository.findAll();
            }
            result.put("code", 200);
            result.put("msg", "获取文章列表成功");
            result.put("data", blogList);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取文章列表失败：" + e.getMessage());
            result.put("data", null);
        }
        return result;
    }

    // 2. 新增博客（POST 请求）
    @PostMapping
    public Map<String, Object> addBlog(@RequestBody Blog blog) {
        Map<String, Object> result = new HashMap<>();
        try {
            Blog savedBlog = blogRepository.save(blog);
            result.put("code", 200);
            result.put("msg", "新增文章成功");
            result.put("data", savedBlog);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "新增文章失败：" + e.getMessage());
            result.put("data", null);
        }
        return result;
    }

    // 3. 根据 ID 删除博客（DELETE 请求）
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteBlog(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            blogRepository.deleteById(id);
            result.put("code", 200);
            result.put("msg", "删除文章成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除文章失败：" + e.getMessage());
        }
        return result;
    }

    // 4. 根据 ID 查询单篇博客详情（GET 请求）
    @GetMapping("/{id}")
    public Map<String, Object> getBlogById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Blog blog = blogRepository.findById(id).orElse(null);
            if (blog != null) {
                result.put("code", 200);
                result.put("msg", "获取文章详情成功");
                result.put("data", blog);
            } else {
                result.put("code", 404);
                result.put("msg", "文章不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取文章详情失败：" + e.getMessage());
        }
        return result;
    }

    // 5. 根据 ID 更新博客（PUT 请求）
    @PutMapping("/{id}")
    public Map<String, Object> updateBlog(@PathVariable Long id, @RequestBody Blog blog) {
        Map<String, Object> result = new HashMap<>();
        try {
            Blog existingBlog = blogRepository.findById(id).orElse(null);
            if (existingBlog != null) {
                existingBlog.setTitle(blog.getTitle());
                existingBlog.setContent(blog.getContent());
                Blog updatedBlog = blogRepository.save(existingBlog);
                result.put("code", 200);
                result.put("msg", "更新文章成功");
                result.put("data", updatedBlog);
            } else {
                result.put("code", 404);
                result.put("msg", "文章不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新文章失败：" + e.getMessage());
        }
        return result;
    }
}