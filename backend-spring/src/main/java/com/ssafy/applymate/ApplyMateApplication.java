package com.ssafy.applymate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ApplyMateApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApplyMateApplication.class, args);
	}

}
