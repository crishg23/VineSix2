package com.example.VineSix.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ContentController {

    @GetMapping("/req/login")
    public String login(){
        return"login";
    }

    @GetMapping("/req/signup")
    public String signup(){
        return "signup";
    }
    
    @GetMapping("/index")
    public String home(){
        return "index";
    }

    @GetMapping("/myHarvests")
    public String myHarvests() {
        return "myHarvests"; 
    }

    @GetMapping("/404")
    public String handle404() {
        return "404";
    }

    @GetMapping("/logout")
    public String logout() {
        return "logout"; 
    }
  
}
