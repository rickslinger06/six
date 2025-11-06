package com.six_service_files;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = {
		"com.six_service_files",
		"com.six_security_library"
})
public class SixServiceFilesApplication {

	public static void main(String[] args) {
		SpringApplication.run(SixServiceFilesApplication.class, args);
	}

}
