package org.example.reading_online;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("org.example.reading_online.mapper")
@SpringBootApplication
public class ReadingOnlineApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReadingOnlineApplication.class, args);
    }

}
