package com.example.demo;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;


/**
 * 控制器类
 * 专门处理 HTTP 请求
 */
@RestController
public class HelloControl {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. 检查数据库连接
    @GetMapping("/hello")
    public String hello() {
        try {
            jdbcTemplate.execute("use myfirst");
            return "✅ Spring Boot 连接 MySQL 成功！";
        } catch (Exception e) {
            return "❌ 连接失败：" + e.getMessage();
        }
    }

    // 2. 创建表（如果不存在）
    /*@GetMapping("/create-table")
    public String createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "name VARCHAR(50) NOT NULL, " +
                     "email VARCHAR(100))";
        jdbcTemplate.execute(sql);
        return "✅ 用户表创建成功！";
    }*/

    // 3. 插入数据
    @CrossOrigin(origins = "*")  // 👈 必须加
    @PostMapping("/insert")
    public String insert(@RequestParam String id, @RequestParam String username) {
        String sql = "INSERT INTO users (id, username) VALUES (?, ?)";
        jdbcTemplate.update(sql, id, username);
        return "✅ 添加用户成功！id：" + id + "，name：" + username;
    }
    
    // 4. 查询所有用户
    @CrossOrigin(origins = "*") 
    @GetMapping("/users")
    public List<Map<String, Object>> getAllUsers() {
        String sql = "SELECT * FROM users";
        return jdbcTemplate.queryForList(sql);
    }
/*  // 5. 根据ID查询用户
    @GetMapping("/user")
    public Map<String, Object> getUserById(@RequestParam int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        return jdbcTemplate.queryForMap(sql, id);
    }

    // 6. 更新用户信息
    @PostMapping("/update")
    public String updateUser(@RequestParam int id, 
                             @RequestParam String name, 
                             @RequestParam String email) {
        String sql = "UPDATE users SET name = ?, email = ? WHERE id = ?";
        int rows = jdbcTemplate.update(sql, name, email, id);
        return rows > 0 ? "✅ 更新成功！" : "❌ 更新失败，用户不存在";
    }

    // 7. 删除用户
    @PostMapping("/delete")
    public String deleteUser(@RequestParam int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        int rows = jdbcTemplate.update(sql, id);
        return rows > 0 ? "✅ 删除成功！" : "❌ 删除失败，用户不存在";
    }
    */
}
