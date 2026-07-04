package com.xxxy.zjx.dao;

import com.xxxy.zjx.model.Goods;
import com.xxxy.zjx.utils.DruidUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品数据访问对象
 * 功能：提供商品表的CRUD操作，支持按名称和类型筛选查询
 */
public class GoodsDao implements BaseDao<Goods> {

    /**
     * 添加商品
     * @param goods 商品对象
     * @return 影响行数
     */
    @Override
    public int add(Goods goods) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "insert into goods(name, price, description, image, typeId) values(?,?,?,?,?)";
        Object[] params = {goods.getName(), goods.getPrice(), goods.getDescription(), goods.getImage(), goods.getTypeId()};
        try {
            return queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 更新商品信息
     * @param goods 商品对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int update(Goods goods) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "update goods set name=?, price=?, description=?, image=?, typeId=? where id=?";
        Object[] params = {goods.getName(), goods.getPrice(), goods.getDescription(), goods.getImage(), goods.getTypeId(), goods.getId()};
        try {
            return queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 删除商品
     * @param goods 商品对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int delete(Goods goods) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "delete from goods where id=?";
        try {
            return queryRunner.update(sql, goods.getId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 查询商品列表（支持按名称和类型筛选）
     * @param goods 查询条件对象
     * @return 商品列表
     */
    @Override
    public List<Goods> getAll(Goods goods) {
        StringBuffer sql = new StringBuffer("select * from goods where 1=1");
        if (goods.getName() != null && !goods.getName().trim().equals("")) {
            sql.append(" and name like '%" + goods.getName() + "%'");
        }
        if (goods.getTypeId() > 0) {
            sql.append(" and typeId=" + goods.getTypeId());
        }
        sql.append(" order by id desc");
        //通过 Druid 连接池获取数据库连接
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        try {
            //执行 SQL 查询，BeanListHandler 自动把每一行数据库记录映射为一个 Goods Java 对象，最终返回 List<Goods>。
            return queryRunner.query(sql.toString(), new BeanListHandler<Goods>(Goods.class));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据商品名称查询商品
     * @param name 商品名称
     * @return 商品对象或null
     */
    @Override
    public Goods getModelByName(String name) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from goods where name=?";
        try {
            return queryRunner.query(sql, new BeanHandler<>(Goods.class), name);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 根据商品ID查询商品
     * @param id 商品ID
     * @return 商品对象或null
     */
    @Override
    public Goods getModelById(Integer id) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from goods where id=?";
        try {
            return queryRunner.query(sql, new BeanHandler<>(Goods.class), id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 分页查询商品列表（支持按名称筛选）
     * @param goods 查询条件对象
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @return 商品列表
     */
    @Override
    public List<Goods> getAllByPage(Goods goods, int pageNo, int pageSize) {
        StringBuffer sql = new StringBuffer("select * from goods where 1=1");
        if (goods.getName() != null && !goods.getName().trim().equals("")) {
            sql.append(" and name like '%" + goods.getName() + "%'");
        }
        sql.append(" order by id desc limit ?,?");
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        try {
            return queryRunner.query(sql.toString(), new BeanListHandler<Goods>(Goods.class), (pageNo - 1) * pageSize, pageSize);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 检查商品名称是否已存在
     * @param name 商品名称
     * @return true-存在，false-不存在
     */
    @Override
    public boolean isExist(String name) {
        Goods goods = getModelByName(name);
        return goods != null;
    }

    /**
     * 获取商品总数
     * @param goods 查询条件对象（未使用）
     * @return 商品总数
     */
    @Override
    public int getCount(Goods goods) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select count(*) from goods";
        try {
            return queryRunner.query(sql, new ScalarHandler<Long>()).intValue();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
