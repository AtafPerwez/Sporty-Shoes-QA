package com.sportyshoes.app.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {
    @GetMapping({"/", "/products", "/register", "/login", "/dashboard", "/profile", "/cart", "/orders"})
    public String page() { return "forward:/index.html"; }
    @GetMapping("/products/{id}")
    public String productPage(@PathVariable String id) { return "forward:/index.html"; }
}
