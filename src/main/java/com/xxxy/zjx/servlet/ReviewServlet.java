package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价管理Servlet
 * 路径: /review/*
 * 功能: 处理商品评价的增删查操作
 * 子路径:
 *   /list - 获取评价列表
 *   /add - 添加评价
 *   /delete - 删除评价
 */
@WebServlet("/review/*")
public class ReviewServlet extends HttpServlet {

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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
            if (path == null || path.equals("/")) {
                result.put("code", 400);
                result.put("msg", "请求路径不能为空");
            } else if (path.equals("/list")) {
                handleList(req, resp);
                return;
            } else if (path.equals("/add")) {
                handleAdd(req, resp);
                return;
            } else if (path.equals("/delete")) {
                handleDelete(req, resp);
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
     * 获取评价列表
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleList(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Map<String, Object>> reviews = new ArrayList<>();
        try {
            Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();
            String sql = "select * from review order by id desc";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> review = new HashMap<>();
                review.put("id", rs.getInt("id"));
                review.put("userId", rs.getInt("userId"));
                review.put("userName", rs.getString("userName"));
                review.put("goodsId", rs.getString("goodsId"));
                review.put("goodsName", rs.getString("goodsName"));
                review.put("score", rs.getInt("score"));
                review.put("content", rs.getString("content"));
                review.put("images", rs.getString("images"));
                review.put("createTime", rs.getString("createTime"));
                review.put("likeCount", rs.getInt("likeCount"));
                reviews.add(review);
            }

            rs.close();
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        resp.getWriter().write(objectMapper.writeValueAsString(reviews));
    }

    /**
     * 添加评价
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleAdd(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> reviewData = objectMapper.readValue(req.getInputStream(), Map.class);

            Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();
            String sql = "insert into review(userId, userName, goodsId, goodsName, score, content, images, createTime, likeCount) values(?,?,?,?,?,?,?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, (Integer) reviewData.get("userId"));
            pstmt.setString(2, (String) reviewData.get("userName"));
            pstmt.setString(3, (String) reviewData.get("goodsId"));
            pstmt.setString(4, (String) reviewData.get("goodsName"));
            pstmt.setInt(5, (Integer) reviewData.get("score"));
            pstmt.setString(6, (String) reviewData.get("content"));
            pstmt.setString(7, (String) reviewData.get("images"));
            pstmt.setString(8, (String) reviewData.get("createTime"));
            pstmt.setInt(9, 0);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "评价成功");
            } else {
                result.put("code", 500);
                result.put("msg", "评价失败");
            }

            pstmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "评价失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 删除评价
     * @param req 请求对象
     * @param resp 响应对象
     * @throws IOException IO异常
     */
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Integer> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int id = data.get("id");

            Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();
            String sql = "delete from review where id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "删除成功");
            } else {
                result.put("code", 404);
                result.put("msg", "删除失败");
            }

            pstmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }
}