package com.middleware.monitoring.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DemoDao {

    private final JdbcTemplate jdbcTemplate;

    public DemoDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean ping() {
        try {
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject("SELECT 1", Boolean.class));
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> listTables() {
        List<String> tables = new ArrayList<>();
        try (Connection connection = jdbcTemplate.getDataSource().getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            tables.add("ERROR: " + e.getMessage());
        }
        return tables;
    }

    public int countDemoRecords() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM demo_records", Integer.class);
        return count == null ? 0 : count;
    }
}
