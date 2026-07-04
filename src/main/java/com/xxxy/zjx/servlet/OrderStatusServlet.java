package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.utils.DruidUtils;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;

/**
 * 订单状态更新Servlet
 * 路径: /order/status
 * 功能: 更新订单状态（已支付→制作中→配送中→已完成）
 */
@WebServlet("/order/status")
public class OrderStatusServlet extends HttpServlet {

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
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
            // 解析请求体
            Map<String, String> data = objectMapper.readValue(req.getInputStream(), Map.class);
            String orderId = data.get("orderId");
            String status = data.get("status");

            // 参数验证
            if (orderId == null || status == null) {
                result.put("code", 400);
                result.put("msg", "参数错误");
                resp.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            // 更新订单状态
            Connection conn = DruidUtils.getConnection();
            String sql = "UPDATE orders SET status = ? WHERE orderId = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, orderId);
            
            int rows = ps.executeUpdate();
            
            // 根据影响行数判断结果
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "状态更新成功");
            } else {
                result.put("code", 404);
                result.put("msg", "订单不存在");
            }
            
            // 关闭资源
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误：" + e.getMessage());
        }

        // 返回JSON结果
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
