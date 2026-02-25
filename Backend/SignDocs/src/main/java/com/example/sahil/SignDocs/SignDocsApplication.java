package com.example.sahil.SignDocs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SignDocsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SignDocsApplication.class, args);
	}

}
