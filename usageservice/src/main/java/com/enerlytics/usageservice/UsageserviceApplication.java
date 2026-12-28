package com.enerlytics.usageservice;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UsageserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UsageserviceApplication.class, args);
	}

}
