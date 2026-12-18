package com.project.mes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling //스케쥴러 활성화
@SpringBootApplication
public class MiniMesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniMesApplication.class, args);
    }

}
