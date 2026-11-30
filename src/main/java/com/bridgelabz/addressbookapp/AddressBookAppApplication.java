/*
 * Starts the Spring Boot application and loads the Address Book HTTP
 * service.
 */
package com.bridgelabz.addressbookapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AddressBookAppApplication {

	public static void main(String[] args) {
		// Pass startup arguments to Spring Boot to create the application context.
		SpringApplication.run(AddressBookAppApplication.class, args);
	}

}
