package org.alwayssuper.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author alwaysSuper
 */
@Slf4j
@EnableCaching
@EnableScheduling
@SpringBootApplication
public class GBT32960Application {
    public static void main(String[] args) {
        //Hikari连接池提供的JDBC Connection连接有效性检测,默认为500毫秒
        System.setProperty("com.zaxxer.hikari.aliveBypassWindowMs", "2000");
        SpringApplication.run(GBT32960Application.class, args);
        log.info("***GBT32960协议网关 启动成功***");
    }
}