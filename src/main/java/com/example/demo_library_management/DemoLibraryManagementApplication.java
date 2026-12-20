package com.example.demo_library_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class DemoLibraryManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoLibraryManagementApplication.class, args);
	}

}
