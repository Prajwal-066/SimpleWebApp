package com.pw.SimpleWebApp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lombok generates common code during compilation, so you do not have to write it by hand.
// @Data generates getters and setters for these fields, plus equals(), hashCode(),
// and toString(). @AllArgsConstructor generates a constructor with all three fields.

// Model class is used to represent the data structure of a product. It contains fields for the product's name, price, and quantity, along with getters and setters for these fields. The productService class uses the product model class to create a list of products and return it to the controller class when requested.

// We have used Lombok library to generate getters, setters, and constructors for the product model class. This reduces boilerplate code and makes the code more concise and readable. The @Data annotation generates getters and setters for all fields, as well as equals(), hashCode(), and toString() methods. The @AllArgsConstructor annotation generates a constructor that takes all fields as parameters.

// This is a part of the Model-View-Controller (MVC) architecture, where the model represents the data and business logic of the application. The product model class is used to represent the data structure of a product, which is then used by the service and controller classes to handle requests related to products.


@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
public class product {

    @Id
    private int prodId;
    private String name;
    private double price;
    private int quantity;

}
