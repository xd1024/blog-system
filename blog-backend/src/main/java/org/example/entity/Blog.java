package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

// @Data：Lombok 注解，自动生成 getter/setter，不用手动写
@Data
// @Entity：表示这是数据库实体类
@Entity
// @Table：对应数据库表名
@Table(name = "blog")
public class Blog {
    // 主键
    @Id
    // 主键自增
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 博客标题
    @Column(nullable = false)  // 非空
    private String title;

    // 博客内容
    @Column(length = 5000)  // 内容长度设大一点
    private String content;

    // 发布时间
    private LocalDateTime createTime;

    // 自动填充创建时间
    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
    }
}