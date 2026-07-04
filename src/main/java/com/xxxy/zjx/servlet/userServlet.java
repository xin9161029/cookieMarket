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
import java.util.HashMap;
import java.util.Map;

@WebServlet("/login")
public class userServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(200);
            return;
        }

        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, String> body = objectMapper.readValue(req.getInputStream(), Map.class);
            String userName = body.get("userName");
            String password = body.get("password");

            if (userName == null || password == null || userName.trim().isEmpty() || password.trim().isEmpty()) {
                result.put("code", 400);
                result.put("msg", "用户名和密码不能为空");
                resp.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            User user = userDao.selectByUsernamePassword(userName, password);
            if (user != null) {
                String token = TokenUtils.generateToken(user.getId(), user.getPassword());
                result.put("code", 200);
                result.put("msg", "登录成功");
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("id", user.getId());
                data.put("userName", user.getUsername());
                data.put("email", user.getEmail());
                data.put("name", user.getName());
                data.put("phone", user.getPhone());
                data.put("address", user.getAddress());
                result.put("data", data);
            } else {
                result.put("code", 400);
                result.put("msg", "用户名或密码错误");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器内部错误：" + e.getMessage());
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
