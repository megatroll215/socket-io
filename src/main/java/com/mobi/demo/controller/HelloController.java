package com.mobi.demo.controller;

import com.mobi.demo.dto.BaseNumber;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class HelloController {
    @GetMapping
    public String hello()
    {
        return new BaseNumber(5.4321).toString();
    }
}


