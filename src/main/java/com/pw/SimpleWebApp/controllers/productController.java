package com.pw.SimpleWebApp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.pw.SimpleWebApp.model.product;
import com.pw.SimpleWebApp.services.productService;

@RestController 
public class productController {
    
    @Autowired 
    productService service;
    // service.getProducts();
    
    // @RequestMapping ("/products")
    // public List<product> products(){
    //     return service.getProducts();
    // }
    @GetMapping ("/products")
    public List<product> products(){
        return service.getProducts();
    }

    // @RequestMapping("/products/{prodId}")
    // public product getProductbyId(@PathVariable int prodId){
    //     return service.getProductbyId(prodId);
    // }
    @GetMapping("/products/{prodId}")
    public product getProductbyId(@PathVariable int prodId){
        return service.getProductbyId(prodId);
    }

    @PostMapping("/products")
    public void addProduct(@RequestBody product prod){
        service.addProduct(prod);
    }

    @PutMapping("/products")
    public void updateProduct(@RequestBody product prod){
        service.updateProduct(prod);
    }

    @DeleteMapping("/products/{prodId}")
    public void deleteProduct(@PathVariable int prodId){
        service.deleteProduct(prodId);
    }
}

// Controller class handles the HTTP request ad ineract with the client. It is responsible for processing incoming requests, handling user input, and returning appropriate responses. In this case, the productController class is a REST controller that handles requests related to products. It uses the productService to retrieve a list of products and returns it as a response to the client.

// As a part of the MVC, Controller class works with the service class to handle the business logic of the application. The controller class receives requests from the client, calls the appropriate methods in the service class to perform operations on the data, and returns the results back to the client as a response. This separation of concerns makes the code more modular, easier to test, and maintainable.

// The controller class uses the @RestController annotation to mark it as a REST controller, which means that its methods return response data directly to the client instead of looking for a page template. The @GetMapping and @PostMapping annotations are used to map HTTP GET and POST requests to the appropriate methods in the controller class. The @PathVariable annotation is used to extract the product ID from the URL path, and the @RequestBody annotation is used to extract the product data from the request body when adding a new product.

// to post(dd) data we go from service to controller and then to postman. In postman we select post method and give the url http://localhost:8080/products and in body we select raw and json format and give the data in json format. Then we click on send button to send the request to the server. The server will process the request and return the response back to the client.

//jackson library is used to convert the json data to java object and vice versa. It is included in the spring boot starter web dependency. It is used to convert the json data to java object when we receive the request from the client and convert the java object to json data when we send the response back to the client.

// normally while getting data the flow is from controller to service and then to postman. In postman we select get method and give the url http://localhost:8080/products or http://localhost:8080/products/{prodId} and click on send button to send the request to the server. The server will process the request and return the response back to the client.