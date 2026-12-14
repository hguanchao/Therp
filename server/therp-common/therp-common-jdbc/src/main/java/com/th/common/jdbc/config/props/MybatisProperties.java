package com.th.common.jdbc.config.props;

import com.baomidou.mybatisplus.annotation.DbType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MyBatis Properties属性类
 */
@Data
@ConfigurationProperties(prefix = "therp.mybatis-plus")
public class MybatisProperties {

    /**
     * 分页最大数
     */
    private Long maxLimit = 100L;

    /**
     * 数据库类型，默认 MySQL，支持 mysql / postgresql（pgsql、postgres 等价）配置切换
     */
    private String dbType = "mysql";

    /**
     * 解析数据库类型，兼容 MyBatis-Plus 的 POSTGRE_SQL 枚举名和 postgresql/pgsql 写法
     *
     * @return MyBatis-Plus 数据库类型
     */
    public DbType resolveDbType() {
        String value = dbType == null || dbType.isBlank()
                ? "mysql" : dbType.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "mysql" -> DbType.MYSQL;
            case "postgres", "postgresql", "pgsql", "postgre_sql" -> DbType.POSTGRE_SQL;
            default -> throw new IllegalArgumentException("不支持的数据库类型: " + dbType);
        };
    }

    /**
     * 溢出总页数后是否进行处理
     */
    private Boolean overflow = false;

    /**
     * 租户配置
     */
    private Tenant tenant = new Tenant();

    /**
     * 数据权限配置
     */
    private DataPermission dataPermission = new DataPermission();

    @Data
    public static class Tenant {
        /**
         * 是否启用租户拦截器，默认关闭：Therp 不做多租户
         */
        private Boolean enabled = false;

        /**
         * 租户字段名称
         */
        private String column = "tenant_id";

        /**
         * 要添加租户的表
         */
        private List<String> tables = new ArrayList<>();
    }

    @Data
    public static class DataPermission {
        /**
         * 部门字段名称
         */
        private String deptColumn = "dept_id";

        /**
         * 创建人字段名称
         */
        private String userColumn = "create_user";
    }

}
