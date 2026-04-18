package com.lab.booking.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseBootstrapRunner implements ApplicationRunner {

    private final DataSource dataSource;

    @Value("classpath:schema.sql")
    private Resource schemaScript;

    @Value("classpath:data.sql")
    private Resource dataScript;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (isInitialized()) {
            log.info("数据库已存在核心表，跳过初始化脚本");
            ensureIncrementColumns();
            return;
        }
        log.info("未检测到核心表，开始执行 schema.sql 和 data.sql 初始化");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setContinueOnError(false);
        populator.addScripts(schemaScript, dataScript);
        DatabasePopulatorUtils.execute(populator, dataSource);
        ensureIncrementColumns();
        log.info("数据库初始化完成");
    }

    private boolean isInitialized() {
        String sql = """
            SELECT COUNT(*)
            FROM information_schema.TABLES
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = 'users'
            """;
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getLong(1) > 0;
            }
        } catch (Exception ex) {
            log.warn("检查数据库初始化状态失败，默认按未初始化处理: {}", ex.getMessage());
        }
        return false;
    }

    private void ensureIncrementColumns() {
        ensureColumn("equipments", "image_url", "ALTER TABLE equipments ADD COLUMN image_url VARCHAR(255)");
    }

    private void ensureColumn(String tableName, String columnName, String alterSql) {
        String checkSql = """
            SELECT COUNT(*)
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE()
              AND TABLE_NAME = '%s'
              AND COLUMN_NAME = '%s'
            """.formatted(tableName, columnName);
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(checkSql)) {
            if (rs.next() && rs.getLong(1) > 0) {
                return;
            }
            statement.execute(alterSql);
            log.info("数据库补丁执行成功：{}.{}", tableName, columnName);
        } catch (Exception ex) {
            log.warn("数据库补丁执行失败：{}.{}，原因：{}", tableName, columnName, ex.getMessage());
        }
    }
}
