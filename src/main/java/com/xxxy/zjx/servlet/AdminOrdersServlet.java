package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.utils.DruidUtils;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端订单列表Servlet
 * 路径: /admin/orders
 * 功能: 获取所有订单列表（包含完整字段：配送类型、配送时间、收货地址等），按创建时间倒序
 */
@WebServlet("/admin/orders")
public class AdminOrdersServlet extends HttpServlet {

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 设置响应类型和跨域头
        resp.setContentType("application/json;charset=utf-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "*");

        Map<String, Object> result = new HashMap<>();

        try {
            // 获取数据库连接
            Connection conn = DruidUtils.getConnection();
            Statement stmt = conn.createStatement();
            
            // 查询所有订单，按ID倒序（即创建时间倒序）
            String sql = "SELECT * FROM orders ORDER BY id DESC";
            ResultSet rs = stmt.executeQuery(sql);

            // 封装订单数据
            List<Map<String, Object>> orders = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                order.put("id", rs.getInt("id"));
                order.put("orderId", rs.getString("orderId"));
                order.put("userId", rs.getInt("userId"));
                order.put("goodsName", rs.getString("goodsName"));
                order.put("items", rs.getString("items"));
                order.put("totalAmount", rs.getDouble("totalAmount"));
                order.put("payMethod", rs.getString("payMethod"));
                order.put("status", rs.getString("status"));
                order.put("deliveryType", rs.getString("deliveryType"));
                order.put("deliveryTime", rs.getString("deliveryTime"));
                order.put("address", rs.getString("address"));
                order.put("createTime", rs.getString("createTime"));
                orders.add(order);
            }

            // 设置成功响应
            result.put("code", 200);
            result.put("data", orders);

            // 关闭资源
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "查询失败：" + e.getMessage());
        }

        // 返回JSON结果
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
