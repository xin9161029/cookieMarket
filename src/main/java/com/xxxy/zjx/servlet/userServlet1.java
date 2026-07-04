package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.dao.UserDao;
import com.xxxy.zjx.model.User;
import com.xxxy.zjx.utils.TokenUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户注册Servlet
 * 路径: /register
 * 功能: 处理用户注册请求，包括用户名校验、邮箱唯一性校验和用户信息保存
 */
@WebServlet("/register")
public class userServlet1 extends HttpServlet {

    /** 用户数据访问对象 */
    private final UserDao userDao = new UserDao();
    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置响应类型和跨域头
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        // 处理预检请求
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(200);
            return;
        }

        Map<String, Object> result = new HashMap<>();
        try {
            // 解析请求体
            Map<String, Object> body = objectMapper.readValue(req.getInputStream(), Map.class);
            String userName = (String) body.get("userName");
            String password = (String) body.get("password");
            String email = (String) body.get("email");
            String phone = (String) body.get("phone");

            System.out.println("用户名: " + userName + ", 密码: " + (password != null ? "***" : "null") + ", 邮箱: " + email + ", 手机号: " + phone);

            // 验证用户名和密码不能为空
            if (userName == null || password == null || userName.trim().isEmpty() || password.trim().isEmpty()) {
                result.put("code", 400);
                result.put("msg", "用户名和密码不能为空");
                resp.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            // 验证用户名是否已存在
            if (userDao.isExist(userName)) {
                result.put("code", 400);
                result.put("msg", "用户名已存在");
                resp.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            // 验证邮箱唯一性（如果提供了邮箱）
            if (email != null && !email.trim().isEmpty()) {
                try {
                    boolean emailExists = userDao.isEmailExist(email.trim());
                    System.out.println("邮箱: " + email.trim() + ", isEmailExist返回值: " + emailExists);
                    if (emailExists) {
                        result.put("code", 400);
                        result.put("msg", "邮箱已被注册");
                        resp.getWriter().write(objectMapper.writeValueAsString(result));
                        return;
                    }
                } catch (SQLException e) {
                    System.err.println("检查邮箱存在失败: " + e.getMessage());
                }
            }

            // 创建用户对象并保存到数据库
            User user = new User(userName, email, password, "", phone, "");
            int n = userDao.add(user);
            System.out.println("注册结果: " + n);
            
            // 注册成功处理
            if (n > 0) {
                User created = userDao.selectByUsernamePassword(userName, password);
                System.out.println("创建的用户: " + (created != null ? created.toString() : "null"));
                
                if (created != null) {
                    // 生成登录Token
                    String token = TokenUtils.generateToken(created.getId(), created.getPassword());
                    result.put("code", 200);
                    result.put("msg", "注册成功");
                    Map<String, Object> data = new HashMap<>();
                    data.put("token", token);
                    data.put("id", created.getId());
                    data.put("userName", created.getUsername());
                    data.put("email", created.getEmail());
                    data.put("phone", created.getPhone());
                    result.put("data", data);
                } else {
                    result.put("code", 500);
                    result.put("msg", "注册成功但无法获取用户信息");
                }
            } else {
                result.put("code", 500);
                result.put("msg", "注册失败，请稍后重试");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器内部错误：" + e.getMessage());
            result.put("stackTrace", e.getClass().getName() + ": " + e.getMessage());
        }
        // 返回结果
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
