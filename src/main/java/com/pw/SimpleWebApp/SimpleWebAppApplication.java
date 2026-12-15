package com.pw.SimpleWebApp;


// Spring Boot has MVC built in, so we can use the @SpringBootApplication annotation to mark this class as a Spring Boot application. This annotation enables component scanning, auto-configuration, and other features of Spring Boot. The main() method is the entry point of the application, which starts the Spring Boot application by calling SpringApplication.run() method.

// In MVC, the controller class handles the HTTP request and interacts with the client. It is responsible for processing incoming requests, handling user input, and returning appropriate responses. The service class contains the business logic of the application, which is called by the controller class to perform operations on the data. The model class represents the data structure of the application, which is used by the service and controller classes to handle requests related to products.

// All three works together to create a complete web application that can handle requests, process data, and return responses to the client. The controller class receives requests from the client, calls the appropriate methods in the service class to perform operations on the data, and returns the results back to the client as a response. The model class is used to represent the data structure of the application, which is then used by the service and controller classes to handle requests related to products.

// Whenever we want to start the tomcat server, run the main() method of this class. It will start the server and we can access the application in the browser by navigating to http://localhost:8080/. The controller class will handle the requests and return appropriate responses to the client.

// We have created 3 packages in this application: controllers, model, and services. The controllers package contains the controller classes that handle HTTP requests and return responses to the client. The model package contains the model classes that represent the data structure of the application. The services package contains the service classes that contain the business logic of the application.

// This is part of building APIs using Spring Boot. The controller class handles the HTTP requests and returns responses to the client. The service class contains the business logic of the application, which is called by the controller class to perform operations on the data. The model class represents the data structure of the application, which is used by the service and controller classes to handle requests related to products.


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SimpleWebAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(SimpleWebAppApplication.class, args);
	}

}
