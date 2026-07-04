package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.dao.OrderDao;
import com.xxxy.zjx.model.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单Servlet
 * 路径: /order
 * 功能: 处理订单创建(POST)和查询用户订单列表(GET)
 */
@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    /** 订单数据访问对象 */
    private final OrderDao orderDao = new OrderDao();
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

        Map<String, Object> result = new HashMap<>();
        try {
            String method = req.getMethod();

            // POST请求：创建订单
            if ("POST".equalsIgnoreCase(method)) {
                Order order = objectMapper.readValue(req.getInputStream(), Order.class);
                int rows = orderDao.add(order);
                if (rows > 0) {
                    result.put("code", 200);
                    result.put("msg", "订单创建成功");
                } else {
                    result.put("code", 500);
                    result.put("msg", "订单创建失败");
                }
            }
            // GET请求：查询用户订单列表
            else if ("GET".equalsIgnoreCase(method)) {
                String userIdStr = req.getParameter("userId");
                if (userIdStr != null) {
                    int userId = Integer.parseInt(userIdStr);
                    List<Order> orders = orderDao.getByUserId(userId);
                    result.put("code", 200);
                    result.put("data", orders);
                } else {
                    result.put("code", 400);
                    result.put("msg", "缺少userId参数");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误：" + e.getMessage());
        }
        // 返回JSON结果
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
