package com.example.policybot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiProperties.class)
public class PolicyChatbotApplication {
    public static void main(String[] args) {
        SpringApplication.run(PolicyChatbotApplication.class, args);
    }
}
