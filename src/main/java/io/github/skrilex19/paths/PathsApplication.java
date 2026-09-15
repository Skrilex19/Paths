package io.github.skrilex19.paths;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "model")
public class PathsApplication {

	public static void main(String[] args) {
		SpringApplication.run(PathsApplication.class, args);
	}

}
