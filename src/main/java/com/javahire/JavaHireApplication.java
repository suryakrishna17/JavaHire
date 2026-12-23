package com.javahire;

import com.javahire.config.ResumeStorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties(ResumeStorageProperties.class)
public class JavaHireApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaHireApplication.class, args);
    }
}
