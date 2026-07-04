package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.dao.UserDao;
import com.xxxy.zjx.model.Order;
import com.xxxy.zjx.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端Servlet
 * 路径: /admin/*
 * 功能: 提供管理端登录、用户管理、订单管理等接口
 * 子路径: /login, /users, /orders, /toggleAdmin, /deleteUser
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    /** 用户数据访问对象 */
    private final UserDao userDao = new UserDao();
    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置响应类型和跨域头
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        // 处理预检请求
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(200);
            return;
        }

        // 获取子路径
        String path = req.getPathInfo();
        Map<String, Object> result = new HashMap<>();

        try {
            // 根据子路径分发请求
            if (path == null || path.equals("/")) {
                result.put("code", 400);
                result.put("msg", "请求路径不能为空");
            } else if (path.equals("/login")) {
                handleLogin(req, resp);
                return;
            } else if (path.equals("/users")) {
                handleGetUsers(req, resp);
                return;
            } else if (path.equals("/orders")) {
                handleGetOrders(req, resp);
                return;
            } else if (path.equals("/toggleAdmin")) {
                handleToggleAdmin(req, resp);
                return;
            } else if (path.equals("/deleteUser")) {
                handleDeleteUser(req, resp);
                return;
            } else {
                result.put("code", 404);
                result.put("msg", "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误：" + e.getMessage());
        }

        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 处理管理员登录
     * 支持超级管理员(admin/admin)和普通管理员登录
     */
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, String> loginData = objectMapper.readValue(req.getInputStream(), Map.class);
            String username = loginData.get("username");
            String password = loginData.get("password");

            // 超级管理员登录
            if ("admin".equals(username) && "admin".equals(password)) {
                User admin = new User();
                admin.setId(0);
                admin.setUsername("admin");
                admin.setName("管理员");
                admin.setIsadmin(true);
                result.put("code", 200);
                result.put("msg", "登录成功");
                result.put("token", "admin_" + 0 + "_" + System.currentTimeMillis());
                result.put("data", admin);
            } else {
                // 普通管理员登录（需验证管理员权限）
                User user = userDao.selectByUsernamePassword(username, password);
                if (user != null && user.isIsadmin()) {
                    result.put("code", 200);
                    result.put("msg", "登录成功");
                    result.put("token", "admin_" + user.getId() + "_" + System.currentTimeMillis());
                    result.put("data", user);
                } else {
                    result.put("code", 401);
                    result.put("msg", "用户名或密码错误，或非管理员账户");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "登录失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 获取所有用户列表
     */
    private void handleGetUsers(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = userDao.getAll(new User());
            result.put("code", 200);
            result.put("data", users);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "获取用户列表失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 获取所有订单列表（按创建时间倒序）
     */
    private void handleGetOrders(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            String sql = "select * from orders order by id desc";
            java.sql.Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();
            java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
            java.sql.ResultSet rs = pstmt.executeQuery();
            java.util.ArrayList<Order> orders = new java.util.ArrayList<>();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderId(rs.getString("orderId"));
                order.setUserId(rs.getInt("userId"));
                order.setGoodsName(rs.getString("goodsName"));
                order.setItems(rs.getString("items"));
                order.setTotalAmount(rs.getString("totalAmount"));
                order.setPayMethod(rs.getString("payMethod"));
                order.setStatus(rs.getString("status"));
                order.setCreateTime(rs.getString("createTime"));
                orders.add(order);
            }
            rs.close();
            pstmt.close();
            conn.close();
            result.put("code", 200);
            result.put("data", orders);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "获取订单列表失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 切换用户管理员身份
     */
    private void handleToggleAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Integer> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int id = data.get("id");

            User user = userDao.getModelById(id);
            if (user != null) {
                user.setIsadmin(!user.isIsadmin());
                userDao.update(user);
                result.put("code", 200);
                result.put("msg", "操作成功");
            } else {
                result.put("code", 404);
                result.put("msg", "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "操作失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 删除用户
     */
    private void handleDeleteUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Integer> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int id = data.get("id");

            User user = new User();
            user.setId(id);
            int rows = userDao.delete(user);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "删除成功");
            } else {
                result.put("code", 404);
                result.put("msg", "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}