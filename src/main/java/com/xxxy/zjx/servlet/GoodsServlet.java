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
import java.util.List;

/**
 * 商品列表Servlet
 * 路径: /allGoods
 * 功能: 获取商品列表，支持按分类ID筛选
 */
@WebServlet("/allGoods")
public class GoodsServlet extends HttpServlet {

    /** 商品数据访问对象 */
    private final GoodsDao goodsDao = new GoodsDao();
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

        try {
            // 获取可选分类ID参数
            String typeIdStr = req.getParameter("typeId");
            Goods goods = new Goods();
            if (typeIdStr != null && !typeIdStr.trim().equals("")) {
                goods.setTypeId(Integer.parseInt(typeIdStr));
            }
            // 查询商品列表
            List<Goods> list = goodsDao.getAll(goods);
            // 返回JSON结果,写回给前端
            resp.getWriter().write(objectMapper.writeValueAsString(list));
        } catch (Exception e) {
            e.printStackTrace();

            resp.getWriter().write("[]");
        }
    }
}
