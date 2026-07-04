package test;

import com.xxxy.zjx.model.User;
import com.xxxy.zjx.utils.DruidUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.junit.Test;

import java.sql.SQLException;

public class dbTest {
    @Test
    public void test(){
        String sql="select * from user where 1=1 or username=?";
        Object[] params={"zjx"};
        QueryRunner queryRunner=new QueryRunner(DruidUtils.getDataSource());
        try {
            User model = queryRunner.query(sql, params, new BeanHandler<>(User.class));
            System.out.println(model);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

