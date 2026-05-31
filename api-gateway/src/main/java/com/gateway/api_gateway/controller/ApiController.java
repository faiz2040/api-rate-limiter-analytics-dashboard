package com.gateway.api_gateway.controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins="*")
public class ApiController {

    @GetMapping("/api/data")
    public String getData() {
        return "You got the secret data!";
    }
    @GetMapping("/api/hello")
    public String getHello(){

        return "Hello world!";
    }


}