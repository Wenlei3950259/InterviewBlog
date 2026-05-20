package com.gcode.blog.tool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 独立的 MySQL 连通性测试工具，不依赖 Spring。
 * 运行：mvn -q exec:java -Dexec.mainClass=com.gcode.blog.tool.MysqlPing
 */
public class MysqlPing {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "root";
        System.out.println("[MysqlPing] connecting " + url + " as " + user + " ...");
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT VERSION()")) {
            if (rs.next()) {
                System.out.println("[MysqlPing] OK. MySQL version = " + rs.getString(1));
            }
            // 显示已有数据库
            try (ResultSet dbs = st.executeQuery("SHOW DATABASES")) {
                System.out.print("[MysqlPing] databases: ");
                while (dbs.next()) System.out.print(dbs.getString(1) + " ");
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("[MysqlPing] FAIL: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            System.exit(1);
        }
    }
}
