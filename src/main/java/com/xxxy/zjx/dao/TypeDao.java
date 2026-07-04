package com.xxxy.zjx.dao;

import com.xxxy.zjx.dao.BaseDao;
import com.xxxy.zjx.model.Type;
import com.xxxy.zjx.utils.DruidUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品类型数据访问对象
 * 功能：提供商品类型表的CRUD操作，支持类型分类管理
 */
public class TypeDao implements BaseDao<Type> {

    /**
     * 添加商品类型
     * @param type 类型对象
     * @return 1-成功，0-失败
     */
    @Override
    public int add(Type type) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "insert into type(name) values(?)";
        int n = 0;
        Object[] params = {type.getName()};
        try {
            n = queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (n > 0) {
            return 1;
        }
        return 0;
    }

    /**
     * 更新商品类型
     * @param type 类型对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int update(Type type) {
        String sql = "update type set name=? where id=?";
        Object[] params = {type.getName(), type.getId()};
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        int n = 0;
        try {
            n = queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return n;
    }

    /**
     * 删除商品类型
     * @param type 类型对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int delete(Type type) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "delete from type where id=?";
        int n = 0;
        Object[] params = {type.getId()};
        try {
            n = queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return n;
    }

    /**
     * 查询商品类型列表（支持按名称筛选）
     * @param type 查询条件对象
     * @return 类型列表
     */
    @Override
    public List<Type> getAll(Type type) {
        StringBuffer sql = new StringBuffer();
        sql.append("select * from type where 1=1");
        if (type.getName() != null && !type.getName().trim().equals("")) {
            sql.append(" and name='" + type.getName() + "'");
        }
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        List<Type> list = new ArrayList<Type>();
        try {
            list = queryRunner.query(sql.toString(), new BeanListHandler<Type>(Type.class));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    /**
     * 根据类型名称查询类型
     * @param name 类型名称
     * @return 类型对象或null
     */
    @Override
    public Type getModelByName(String name) {
        String sql = "select * from type where name=?";
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        Type model = null;
        try {
            model = queryRunner.query(sql, new BeanHandler<>(Type.class), name);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return model;
    }

    /**
     * 根据类型ID查询类型
     * @param id 类型ID
     * @return 类型对象或null
     */
    @Override
    public Type getModelById(Integer id) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from type where id=?";
        try {
            return queryRunner.query(sql, new BeanHandler<Type>(Type.class), id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 分页查询商品类型列表（支持按名称筛选）
     * @param type 查询条件对象
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @return 类型列表
     */
    @Override
    public List<Type> getAllByPage(Type type, int pageNo, int pageSize) {
        StringBuffer sql = new StringBuffer();
        sql.append("select * from type where 1=1");
        if (type.getName() != null && !type.getName().trim().equals("")) {
            sql.append(" and name='" + type.getName() + "'");
        }
        sql.append(" limit ?,? ");
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        List<Type> list = new ArrayList<Type>();
        try {
            list = queryRunner.query(sql.toString(), new BeanListHandler<Type>(Type.class), (pageNo - 1) * pageSize, pageSize);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    /**
     * 检查类型名称是否已存在
     * @param name 类型名称
     * @return true-存在，false-不存在
     */
    @Override
    public boolean isExist(String name) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from type where name=?";
        Type t = null;
        try {
            t = queryRunner.query(sql, new BeanHandler<Type>(Type.class), name);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (t == null) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * 获取类型总数
     * @param type 查询条件对象（未使用）
     * @return 类型总数
     */
    @Override
    public int getCount(Type type) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select count(*) from type";
        try {
            return queryRunner.query(sql, new ScalarHandler<Long>()).intValue();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
