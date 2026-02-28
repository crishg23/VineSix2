package com.example.VineSix.Controller;

import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Repository.WinemakerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrationController {
    
    @Autowired
    private WinemakerRepository winemakerRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping(value = "/req/signup", consumes = "application/json")
    public Winemaker createUser(@RequestBody Winemaker user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return winemakerRepository.save(user);
    }   
}