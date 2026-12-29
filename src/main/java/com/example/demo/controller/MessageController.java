package com.example.demo.controller;

import com.example.demo.service.MessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {

    private final MessageService messageservice;

    public MessageController(MessageService messageservice) {

        this.messageservice = messageservice;

    }

    @GetMapping("/hello")
    public String sayHello() {

        return "Hello Tanmay - " + messageservice.getMessage();

    }
}
