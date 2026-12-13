package io.github.konradwojdyna.trenerapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

@Modulithic(sharedModules = "shared")
@SpringBootApplication
public class TrenerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrenerApplication.class, args);
	}
}