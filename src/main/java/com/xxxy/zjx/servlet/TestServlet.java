package com.xxxy.zjx.servlet;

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

@WebServlet("/test")
public class TestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=utf-8");
        resp.getWriter().write("=== 数据库连接测试 ===\n\n");

        try {
            Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();
            resp.getWriter().write("✅ 数据库连接成功！\n\n");

            String checkTable = "SHOW TABLES LIKE 'user'";
            PreparedStatement pstmt = conn.prepareStatement(checkTable);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                resp.getWriter().write("✅ user 表存在\n\n");

                String checkColumns = "DESCRIBE user";
                PreparedStatement colStmt = conn.prepareStatement(checkColumns);
                ResultSet colRs = colStmt.executeQuery();
                resp.getWriter().write("=== user 表结构 ===\n");
                while (colRs.next()) {
                    String field = colRs.getString("Field");
                    String type = colRs.getString("Type");
                    String nullAble = colRs.getString("Null");
                    String key = colRs.getString("Key");
                    resp.getWriter().write(String.format("%-20s %-20s %-10s %-10s\n", field, type, nullAble, key));
                }
                colRs.close();
                colStmt.close();
            } else {
                resp.getWriter().write("❌ user 表不存在！\n");
                resp.getWriter().write("需要创建 user 表：\n");
                resp.getWriter().write("CREATE TABLE user (\n");
                resp.getWriter().write("    id INT AUTO_INCREMENT PRIMARY KEY,\n");
                resp.getWriter().write("    username VARCHAR(50) NOT NULL,\n");
                resp.getWriter().write("    email VARCHAR(100),\n");
                resp.getWriter().write("    password VARCHAR(100) NOT NULL,\n");
                resp.getWriter().write("    name VARCHAR(50),\n");
                resp.getWriter().write("    phone VARCHAR(20),\n");
                resp.getWriter().write("    address TEXT,\n");
                resp.getWriter().write("    isadmin TINYINT DEFAULT 0,\n");
                resp.getWriter().write("    isvalidate TINYINT DEFAULT 0\n");
                resp.getWriter().write(");\n");
            }
            rs.close();
            pstmt.close();
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().write("❌ 数据库连接失败: " + e.getMessage() + "\n");
        }
    }
}