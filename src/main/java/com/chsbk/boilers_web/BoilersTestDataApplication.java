package com.chsbk.boilers_web;

import com.chsbk.boilers_web.configs.TestGenProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties(TestGenProperties.class)
public class BoilersTestDataApplication {
	public static void main(String[] args) {
		SpringApplication.run(BoilersTestDataApplication.class, args);
	}
}
