package com.pw.SimpleWebApp.services;
import  com.pw.SimpleWebApp.model.product;
import com.pw.SimpleWebApp.repository.ProductRepo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


// Here Service annotation is used to mark the class as a service provider. It is a specialization of the @Component annotation, which allows Spring to automatically detect and register the class as a bean in the application context. The productService class provides business logic related to products, such as retrieving a list of products. In this case, it contains a hardcoded list of products and a method getProducts() that returns that list.

// We usually do not write business logic in the controller class. Instead, we create a separate service class to handle the business logic. The controller class then calls the service class to perform the necessary operations and return the results to the client. This separation of concerns makes the code more modular, easier to test, and maintainable.

// Here model class is used to represent the data structure of a product. It contains fields for the product's name, price, and quantity, along with getters and setters for these fields. The productService class uses the product model class to create a list of products and return it to the controller class when requested.

// We have used Lombok library to generate getters, setters, and constructors for the product model class. This reduces boilerplate code and makes the code more concise and readable. The @Data annotation generates getters and setters for all fields, as well as equals(), hashCode(), and toString() methods. The @AllArgsConstructor annotation generates a constructor that takes all fields as parameters.

// This is a part of MVC archiecture, here service class is used to handle the business logic of the application. It contains methods that perform operations on the data and return the results to the controller class. The controller class then sends the results back to the client as a response.

@Service 
public class productService {

    @Autowired
    ProductRepo repo;
    
     List<product> products = new ArrayList<>(Arrays.asList(
        new product(101, "Laptop", 1000.0, 5),
        new product(102, "Smartphone", 500.0, 10),
        new product(103,"Tablet", 300.0, 7)
    ));

    public List<product> getProducts(){
        // return products;
        return repo.findAll();
    }

    public product getProductbyId(int prodId){
        // return products.stream()
        //     .filter(p -> p.getProdId() == prodId)
        //     .findFirst().get();
        return repo.findById(prodId).orElse(new product());
    }

    public void addProduct(product prod){
        // products.add(prod);
        repo.save(prod);
    }

    public void updateProduct(product prod){
        // int index = 0;
        // for(int i = 0; i < products.size(); i++){
        //     if(products.get(i).getProdId() == prod.getProdId()){
        //         index = i;
        //     }
        // }

        // products.set(index, prod);
        
        repo.save(prod);
    }

    public void deleteProduct(int prodId){
        // int index = 0;
        // for(int i = 0; i < products.size(); i++){
        //     if(products.get(i).getProdId() == prodId){
        //         index = i;
        //     }
        //     else{
        //         System.out.println("Product not found");
        //     }
        // }
        //  products.remove(index);
       
        
        repo.deleteById(prodId);;
    }
}
