package edu.software.PBL_Management_System;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
@MapperScan("edu.software.PBL_Management_System.mapper")
public class PBL_Management_SystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(PBL_Management_SystemApplication.class, args);
        log.info("启动成功,通过http://localhost:8080");
    }
}
