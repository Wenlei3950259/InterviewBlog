package com.gcode.blog.tool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * 初始化数据库：创建 blog_prod 与 blog_test。
 */
public class MysqlInit {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://127.0.0.1:3306/?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        try (Connection conn = DriverManager.getConnection(url, "root", "root");
             Statement st = conn.createStatement()) {
            for (String db : new String[]{"blog_prod", "blog_test"}) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + db + "` " +
                        "DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci");
                System.out.println("[MysqlInit] ensured database: " + db);
            }
        }
    }
}
