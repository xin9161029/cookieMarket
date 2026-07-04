package com.xxxy.zjx.utils;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class DruidUtils {
    private static DataSource dataSource;

    static {
        try {
            InputStream is = DruidUtils.class.getClassLoader().getResourceAsStream("druid.properties");
            Properties properties = new Properties();

            properties.load(is);

            dataSource = DruidDataSourceFactory.createDataSource(properties);

            if(is!=null){
                is.close();
            }

        } catch (IOException e) {
            throw new RuntimeException("初始化Druid连接池失败", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static DruidDataSource getDataSource() {
        return (DruidDataSource) dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void close(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("关闭资源失败",e);
        }
    }

    public static void close(Connection conn, PreparedStatement stmt) {
        close(conn, stmt, null);
    }

}
