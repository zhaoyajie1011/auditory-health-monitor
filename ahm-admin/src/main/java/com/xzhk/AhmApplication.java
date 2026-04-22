package com.xzhk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动程序
 *
 * @author xzhk
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class AhmApplication {
    public static void main(String[] args) {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(AhmApplication.class, args);
        System.out.println("启动成功");
    }
}
