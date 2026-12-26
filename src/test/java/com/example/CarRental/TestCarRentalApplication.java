package com.example.CarRental;

import org.springframework.boot.SpringApplication;

public class TestCarRentalApplication {

	public static void main(String[] args) {
		SpringApplication.from(CarRentalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
