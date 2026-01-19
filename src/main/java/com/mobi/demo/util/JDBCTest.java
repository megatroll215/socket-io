package com.mobi.demo.util;

import com.google.gson.Gson;
import com.mobi.demo.DemoApplication;
import com.mobi.demo.dto.User;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.List;


public class JDBCTest {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext ctx =
                     new SpringApplicationBuilder(DemoApplication.class)
                             .web(WebApplicationType.NONE)
                             .run(args)) {

            JdbcTemplate jdbcTemplate = ctx.getBean(JdbcTemplate.class);
            String sql = "SELECT * FROM `User`";
            List<User> u=  jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(User.class));
            System.out.println(new Gson().toJson(u));

        }
    }
}
