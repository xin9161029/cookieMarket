package com.xxxy.zjx.dao;

import com.xxxy.zjx.model.Order;
import com.xxxy.zjx.utils.DruidUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;

import java.sql.SQLException;
import java.util.List;

/**
 * 订单数据访问对象
 * 功能：提供订单表的CRUD操作，支持按用户ID查询订单列表
 */
public class OrderDao {

    /**
     * 添加订单
     * @param order 订单对象
     * @return 影响行数
     */
    public int add(Order order) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "insert into `orders`(`orderId`, `userId`, `goodsName`, `items`, `totalAmount`, `payMethod`, `status`, `createTime`, `deliveryType`, `address`, `deliveryTime`) values(?,?,?,?,?,?,?,?,?,?,?)";
        Object[] params = {
                order.getOrderId(), order.getUserId(), order.getGoodsName(), order.getItems(),
                order.getTotalAmount(), order.getPayMethod(), order.getStatus(), order.getCreateTime(),
                order.getDeliveryType(), order.getAddress(), order.getDeliveryTime()
        };
        try {
            return queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据用户ID查询订单列表（按创建时间逆序）
     * @param userId 用户ID
     * @return 订单列表
     */
    public List<Order> getByUserId(int userId) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from orders where userId=? order by id desc";
        try {
            return queryRunner.query(sql, new BeanListHandler<>(Order.class), userId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
