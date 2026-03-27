package com.yupi.springusercenter;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication

@MapperScan("com.yupi.springusercenter.mapper")
public class SpringUsercenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringUsercenterApplication.class, args);
    }

}
