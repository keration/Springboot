package org.example.reading_online;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@MapperScan("org.example.reading_online.mapper")
@SpringBootApplication
@EnableScheduling
@EnableMethodSecurity
public class ReadingOnlineApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReadingOnlineApplication.class, args);
    }

}
