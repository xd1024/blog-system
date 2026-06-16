package org.example.controller;

import org.example.entity.User;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserRepository userRepository;

    // 1. 新增：查询用户名是否存在
    @GetMapping("/check-username")
    public Map<String, Object> checkUsername(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询用户名是否已存在
            boolean exists = userRepository.existsByUsername(username);
            result.put("code", 200);
            result.put("msg", exists ? "用户名已存在" : "用户名可用");
            result.put("data", exists); // true=已存在，false=可用
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "查询用户名失败：" + e.getMessage());
            result.put("data", true); // 异常时默认认为已存在，避免注册异常
        }
        return result;
    }


    // 注册
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        // 检查用户名是否存在
        if (userRepository.findByUsername(user.getUsername()) != null) {
            result.put("code", 400);
            result.put("msg", "用户名已存在");
            return result;
        }
        // 简单加密（生产环境建议用BCrypt）
        user.setPassword(user.getPassword() + "_encrypt");
        userRepository.save(user);
        result.put("code", 200);
        result.put("msg", "注册成功");
        return result;
    }

    // 登录
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        User dbUser = userRepository.findByUsername(user.getUsername());
        if (dbUser == null) {
            result.put("code", 400);
            result.put("msg", "用户名不存在");
            return result;
        }
        // 验证密码
        if (!dbUser.getPassword().equals(user.getPassword() + "_encrypt")) {
            result.put("code", 400);
            result.put("msg", "密码错误");
            return result;
        }
        // 生成token（生产环境建议用JWT）
        String token = UUID.randomUUID().toString();
        result.put("code", 200);
        result.put("msg", "登录成功");
        result.put("token", token);
        result.put("username", dbUser.getUsername());
        return result;
    }
}