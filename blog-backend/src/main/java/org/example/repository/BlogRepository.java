package org.example.repository;

import org.example.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository<实体类, 主键类型>：自带增删改查方法
public interface BlogRepository extends JpaRepository<Blog, Long> {
}