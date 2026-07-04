package com.xxxy.zjx.dao;

import com.xxxy.zjx.model.User;
import com.xxxy.zjx.utils.DruidUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象
 * 功能：提供用户表的CRUD操作，包括注册、登录验证、邮箱唯一性检查等
 */
public class UserDao implements BaseDao<User>{

    /**
     * 添加用户（注册）
     * @param user 用户对象
     * @return 1-成功，0-失败
     */
    @Override
    public int add(User user) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "insert into user(username,email,password,name,phone,address,isadmin,isvalidate) values(?,?,?,?,?,?,?,?)";
        int n = 0;
        Object[] params = {user.getUsername(),user.getEmail(),user.getPassword(),user.getName(),user.getPhone(),user.getAddress(),user.isIsadmin(),user.isIsvalidate()};
        try {
            n=queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (n>0){
            return 1;
        }
        return 0;
    }

    /**
     * 更新用户信息
     * @param user 用户对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int update(User user) {
        String sql="update user set username=?,password=?,name=?,phone=?,address=?,email=?,isadmin=?,isvalidate=?"
                + " where id=?";
        Object params[]={user.getUsername(),user.getPassword(),user.getName(),user.getPhone(),
                user.getAddress(),user.getEmail(),user.isIsadmin(),user.isIsvalidate(),user.getId()};
        QueryRunner queryRunner=new QueryRunner(DruidUtils.getDataSource());
        int n = 0;
        try {
            n=queryRunner.update(sql,params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return n;
    }

    /**
     * 删除用户
     * @param user 用户对象（必须包含id）
     * @return 影响行数
     */
    @Override
    public int delete(User user) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "delete from user where id = ?";
        int n = 0;
        Object params[] = {user.getId()};
        try {
            n = queryRunner.update(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return n;
    }

    /**
     * 查询用户列表（支持多条件筛选）
     * @param user 查询条件对象
     * @return 用户列表
     */
    @Override
    public List<User> getAll(User user) {
        StringBuffer sql=new StringBuffer();
        sql.append("select * from user where 1=1");
        if((user.getUsername() != null) && !user.getUsername().trim().equals("")) {
            sql.append(" and username='" + user.getUsername() + "'");
        }
        if((user.getPhone() != null) && !user.getPhone().trim().equals("")) {
            sql.append(" and phone='" + user.getPhone() + "'");
        }
        if((user.getAddress() != null) && !user.getAddress().trim().equals("")) {
            sql.append(" and address='" + user.getAddress() + "'");
        }
        if((user.getEmail() != null) && !user.getEmail().trim().equals("")) {
            sql.append(" and email='" + user.getEmail() + "'");
        }
        if (user.getName()!=null && !user.getName().trim().equals("")){
            sql.append(" and name='" + user.getName() + "'");
        }
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        List<User> list = new ArrayList<User>();
        try {
            list=queryRunner.query(sql.toString(), new BeanListHandler<User>(User.class));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    /**
     * 根据用户名查询用户
     * @param name 用户名
     * @return 用户对象或null
     */
    @Override
    public User getModelByName(String name) {
        String sql="select * from user where username=?";
        Object params[]={name};
        QueryRunner queryRunner=new QueryRunner(DruidUtils.getDataSource());
        User model = null;
        try {
            model=queryRunner.query(sql, new BeanHandler<>(User.class), name);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return model;
    }

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象或null
     */
    @Override
    public User getModelById(Integer id) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from user where id=?";
        try {
            return queryRunner.query(sql, new BeanHandler<User>(User.class),id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 分页查询用户列表
     * @param user 查询条件对象
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @return 用户列表
     */
    @Override
    public List<User> getAllByPage(User user, int pageNo, int pageSize) {
        StringBuffer sql=new StringBuffer();
        sql.append("select * from user where 1=1");
        if((user.getUsername() != null) && !user.getUsername().trim().equals("")) {
            sql.append(" and username='" + user.getUsername() + "'");
        }
        if((user.getPhone() != null) && !user.getPhone().trim().equals("")) {
            sql.append(" and phone='" + user.getPhone() + "'");
        }
        if((user.getAddress() != null) && !user.getAddress().trim().equals("")) {
            sql.append(" and address='" + user.getAddress() + "'");
        }
        if((user.getEmail() != null) && !user.getEmail().trim().equals("")) {
            sql.append(" and email='" + user.getEmail() + "'");
        }
        if (user.getName()!=null && !user.getName().trim().equals("")){
            sql.append(" and name='" + user.getName() + "'");
        }
        sql.append(" limit ?,? ");
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        List<User> list = new ArrayList<User>();
        try {
            list=queryRunner.query(sql.toString(), new BeanListHandler<User>(User.class), (pageNo-1)*pageSize,pageSize );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    /**
     * 检查用户名是否已存在
     * @param name 用户名
     * @return true-存在，false-不存在
     */
    @Override
    public boolean isExist(String name) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from user where username = ?";
        User u = null;
        try {
            u = queryRunner.query(sql, new BeanHandler<User>(User.class),name  );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if(u==null) {
            return false;
        }else {
            return true;
        }
    }

    /**
     * 获取用户总数
     * @param user 查询条件对象（未使用）
     * @return 用户总数
     */
    @Override
    public int getCount(User user) {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select count(*) from user";
        try {
            return queryRunner.query(sql, new ScalarHandler<Long>()).intValue();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 检查邮箱是否已存在（排除空邮箱）
     * @param email 邮箱地址
     * @return true-存在，false-不存在
     * @throws SQLException 数据库异常
     */
    public boolean isEmailExist(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from user where email = ? AND email IS NOT NULL AND email != ''";
        System.out.println("isEmailExist - SQL: " + sql + ", 参数: " + email.trim());
        User u = queryRunner.query(sql, new BeanHandler<User>(User.class), email.trim());
        System.out.println("isEmailExist - 查询结果: " + (u != null ? u.toString() : "null"));
        return u != null;
    }

    /**
     * 根据用户名和密码查询用户（登录验证）
     * @param username 用户名
     * @param password 密码
     * @return 用户对象或null
     * @throws SQLException 数据库异常
     */
    public User selectByUsernamePassword(String username,String password) throws SQLException {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from user where username=? and password=?";
        return queryRunner.query(sql, new BeanHandler<User>(User.class),username,password);
    }

    /**
     * 根据邮箱和密码查询用户（登录验证）
     * @param email 邮箱
     * @param password 密码
     * @return 用户对象或null
     * @throws SQLException 数据库异常
     */
    public User selectByEmailPassword(String email,String password) throws SQLException {
        QueryRunner queryRunner = new QueryRunner(DruidUtils.getDataSource());
        String sql = "select * from user where email=? and password=?";
        return queryRunner.query(sql, new BeanHandler<User>(User.class),email,password);
    }

}
