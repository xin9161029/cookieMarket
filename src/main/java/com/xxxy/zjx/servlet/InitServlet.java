package com.xxxy.zjx.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/init")
public class InitServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=utf-8");
        resp.getWriter().write("正在初始化数据库...\n");

        try {
            Connection conn = com.xxxy.zjx.utils.DruidUtils.getDataSource().getConnection();

            String createReviewTable = "CREATE TABLE IF NOT EXISTS review (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "userId INT NOT NULL," +
                    "userName VARCHAR(50) NOT NULL," +
                    "goodsId VARCHAR(100) NOT NULL," +
                    "goodsName VARCHAR(100) NOT NULL," +
                    "score INT NOT NULL," +
                    "content TEXT," +
                    "images TEXT," +
                    "createTime VARCHAR(50)," +
                    "likeCount INT DEFAULT 0," +
                    "FOREIGN KEY (userId) REFERENCES user(id) ON DELETE CASCADE" +
                    ")";

            PreparedStatement pstmt = conn.prepareStatement(createReviewTable);
            pstmt.executeUpdate();
            pstmt.close();

            resp.getWriter().write("✅ review 表创建成功\n");

            String checkData = "SELECT COUNT(*) as count FROM review";
            PreparedStatement checkStmt = conn.prepareStatement(checkData);
            java.sql.ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt("count") == 0) {
                String insertData = "INSERT INTO review (userId, userName, goodsId, goodsName, score, content, images, createTime, likeCount) VALUES " +
                        "(1, '蛋糕爱好者', '草莓奶油蛋糕', '草莓奶油蛋糕', 5, '太好吃了！奶油非常细腻，草莓也很新鲜，强烈推荐！', '[]', '2024-06-28 14:30', 12)," +
                        "(1, '甜品控', '巧克力慕斯', '巧克力慕斯', 4, '巧克力味道很浓郁，就是稍微有点甜，整体不错。', '[]', '2024-06-27 10:15', 8)," +
                        "(2, '吃货小王', '提拉米苏', '提拉米苏', 5, '入口即化，咖啡味和可可味完美融合，太棒了！', '[]', '2024-06-26 16:45', 15)," +
                        "(2, '美食家', '芝士蛋糕', '芝士蛋糕', 4, '芝士味很足，口感绵密，下次还会再买。', '[]', '2024-06-25 09:20', 5)";

                PreparedStatement insertStmt = conn.prepareStatement(insertData);
                insertStmt.executeUpdate();
                insertStmt.close();

                resp.getWriter().write("✅ 初始化示例数据成功\n");
            } else {
                resp.getWriter().write("ℹ️ review 表已有数据，跳过初始化\n");
            }

            conn.close();
            resp.getWriter().write("\n数据库初始化完成！");

        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().write("❌ 数据库初始化失败: " + e.getMessage());
        }
    }
}