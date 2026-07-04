package com.xxxy.zjx.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxxy.zjx.dao.GoodsDao;
import com.xxxy.zjx.model.Goods;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/goods/*")
public class GoodsAdminServlet extends HttpServlet {

    private final GoodsDao goodsDao = new GoodsDao();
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
            } else if (path.equals("/add")) {
                handleAdd(req, resp);
                return;
            } else if (path.equals("/update")) {
                handleUpdate(req, resp);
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

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Goods goods = objectMapper.readValue(req.getInputStream(), Goods.class);
            int rows = goodsDao.add(goods);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "添加成功");
            } else {
                result.put("code", 500);
                result.put("msg", "添加失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "添加失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Goods goods = objectMapper.readValue(req.getInputStream(), Goods.class);
            int rows = goodsDao.update(goods);
            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "更新成功");
            } else {
                result.put("code", 500);
                result.put("msg", "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Integer> data = objectMapper.readValue(req.getInputStream(), Map.class);
            int id = data.get("id");

            Goods goods = new Goods();
            goods.setId(id);
            int rows = goodsDao.delete(goods);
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