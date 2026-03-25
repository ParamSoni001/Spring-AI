package com.example.SpringAI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class MultiModelApplication {

	public static void main(String[] args) {
		SpringApplication.run(MultiModelApplication.class, args);
	}

}
