package com.gt.base.learn.config;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

/**
 * 数据源配置类
 * 
 * 功能说明：
 * 1. 配置 SQLite 数据库连接
 * 2. 初始化数据库表结构和默认数据
 * 
 * SQLite 特点：
 * - 轻量级嵌入式数据库，无需安装数据库服务
 * - 数据存储在单个文件中（parking.db）
 * - 适合小型应用和开发测试环境
 */
@Configuration
public class DataSourceConfig {

    /**
     * 配置数据源
     * 
     * 创建 SQLite 数据源，数据库文件为项目根目录下的 parking.db
     * 
     * @return DataSource 数据源对象
     */
    @Bean
    public DataSource dataSource() {
        return DataSourceBuilder.create()
                .driverClassName("org.sqlite.JDBC")  // SQLite JDBC 驱动
                .url("jdbc:sqlite:parking.db")        // 数据库文件路径
                .build();
    }

    /**
     * 配置数据源初始化器
     * 
     * 功能：
     * 1. 应用启动时自动执行 schema.sql 脚本
     * 2. 创建数据库表结构
     * 3. 插入默认的收费规则数据
     * 
     * @param dataSource 数据源对象
     * @return DataSourceInitializer 初始化器对象
     */
    @Bean
    public DataSourceInitializer dataSourceInitializer(DataSource dataSource) {
        // 创建数据库脚本执行器
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema.sql"));  // 加载 SQL 脚本
        populator.setSeparator(";");  // 设置语句分隔符

        // 创建数据源初始化器
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}
