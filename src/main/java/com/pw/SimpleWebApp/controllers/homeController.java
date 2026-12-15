package com.pw.SimpleWebApp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

// Marks this class as a web controller. Its methods return response data (here, plain text)
// directly to the browser instead of looking for a page template.
@RestController
// Alternative: @Controller marks a web controller, but needs @ResponseBody on methods
// when you want to send returned data directly instead of displaying a page.
// @Controller
public class homeController {

    // Connects requests for the "/" URL to this method.
    @RequestMapping("/")
    // Not needed with @RestController: it already includes @ResponseBody behavior.
    // @ResponseBody
    public String greet(){
        return "Welcome to the test app";
    }

    @RequestMapping ("/about")
    public String about(){
        return "Testing.....";
    }
}
