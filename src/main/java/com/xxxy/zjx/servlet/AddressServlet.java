package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.dao.UserDao;
import com.xxxy.zjx.model.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 地址管理Servlet
 * 路径: /address/*
 * 功能: 处理用户地址的增删查操作
 * 子路径:
 *   /list - 获取用户地址列表
 *   /save - 保存用户地址
 *   /delete - 删除用户地址
 */
@WebServlet("/address/*")
public class AddressServlet extends HttpServlet {

    /** 用户数据访问对象 */
    private final UserDao userDao = new UserDao();
    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(200);
            return;
        }

        String path = req.getPathInfo();
        Map<String, Object> result = new HashMap<>();

        try {
            if (path.equals("/list")) {
                handleGetAddresses(req, resp);
            } else if (path.equals("/save")) {
                handleSaveAddress(req, resp);
            } else if (path.equals("/delete")) {
                handleDeleteAddress(req, resp);
            } else {
                result.put("code", 404);
                result.put("msg", "接口不存在");
                resp.getWriter().write(objectMapper.writeValueAsString(result));
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误：" + e.getMessage());
            resp.getWriter().write(objectMapper.writeValueAsString(result));
        }
    }

    /**
     * 获取用户地址列表
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleGetAddresses(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            int userId = Integer.parseInt(req.getParameter("userId"));
            User user = userDao.getModelById(userId);
            if (user != null) {
                String addressJson = user.getAddress();
                if (addressJson == null || addressJson.isEmpty()) {
                    result.put("code", 200);
                    result.put("data", new java.util.ArrayList<>());
                } else {
                    try {
                        result.put("code", 200);
                        result.put("data", objectMapper.readValue(addressJson, List.class));
                    } catch (Exception e) {
                        java.util.ArrayList<Object> list = new java.util.ArrayList<>();
                        list.add(java.util.Collections.singletonMap("detail", addressJson));
                        result.put("code", 200);
                        result.put("data", list);
                    }
                }
            } else {
                result.put("code", 404);
                result.put("msg", "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "获取地址失败：" + e.getMessage());
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 保存用户地址
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleSaveAddress(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int userId = (Integer) data.get("userId");
            List<Map<String, Object>> addresses = (List<Map<String, Object>>) data.get("addresses");

            User user = userDao.getModelById(userId);
            if (user != null) {
                String addressJson = objectMapper.writeValueAsString(addresses);
                user.setAddress(addressJson);
                userDao.update(user);
                result.put("code", 200);
                result.put("msg", "地址保存成功");
            } else {
                result.put("code", 404);
                result.put("msg", "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "保存地址失败：" + e.getMessage());
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 删除用户地址
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleDeleteAddress(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int userId = (Integer) data.get("userId");
            int index = (Integer) data.get("index");

            User user = userDao.getModelById(userId);
            if (user != null) {
                String addressJson = user.getAddress();
                if (addressJson == null || addressJson.isEmpty()) {
                    addressJson = "[]";
                }
                List<Map<String, Object>> addresses = objectMapper.readValue(addressJson, List.class);
                if (index >= 0 && index < addresses.size()) {
                    addresses.remove(index);
                    user.setAddress(objectMapper.writeValueAsString(addresses));
                    userDao.update(user);
                    result.put("code", 200);
                    result.put("msg", "地址删除成功");
                } else {
                    result.put("code", 400);
                    result.put("msg", "无效的地址索引");
                }
            } else {
                result.put("code", 404);
                result.put("msg", "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除地址失败：" + e.getMessage());
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}