package com.kaoqin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.kaoqin.mapper")
public class KaoqinApplication {
    public static void main(String[] args) {
        SpringApplication.run(KaoqinApplication.class, args);
    }
}
