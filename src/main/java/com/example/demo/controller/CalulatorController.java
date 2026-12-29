package com.example.demo.controller;

import com.example.demo.service.CalculatorService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class CalulatorController {

    private final CalculatorService calculatorservice;

    public CalulatorController(CalculatorService calculatorservice) {

        this.calculatorservice = calculatorservice;

    }

    @GetMapping("/add")
    public int add() {

        return calculatorservice.add(10,20);

    }

    @GetMapping("/subtract")
    public int subtract() {

        return calculatorservice.subtract(20,10);

    }

    @GetMapping("/multiply")
    public int multiply() {

        return calculatorservice.multiply(10,20);

    }
}
