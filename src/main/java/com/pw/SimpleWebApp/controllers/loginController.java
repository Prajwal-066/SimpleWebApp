package com.pw.SimpleWebApp.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Spring MVC's DispatcherServlet is the Front Controller: it receives web requests
// and uses registered mappings such as @RequestMapping below to find the right method.
@RestController
public class loginController {
    
    // Maps requests for "/login" to the login() method.
    @RequestMapping("/login")

    public String login(){
        return "Please click on login/signup....";
    }
}
