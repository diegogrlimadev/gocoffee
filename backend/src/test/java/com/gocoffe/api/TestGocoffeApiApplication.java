package com.gocoffe.api;

import org.springframework.boot.SpringApplication;

public class TestGocoffeApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(GocoffeApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
