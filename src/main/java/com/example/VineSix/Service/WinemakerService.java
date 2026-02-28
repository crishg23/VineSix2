package com.example.VineSix.Service;

import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Repository.WinemakerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor 
public class WinemakerService implements UserDetailsService {
    
    @Autowired
    private WinemakerRepository repository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<Winemaker> winemaker = repository.findByEmail(email);
        if (winemaker.isPresent()) {
            Winemaker winemakerObj = winemaker.get();
            return User.builder()
                    .username(winemakerObj.getEmail()) 
                    .password(winemakerObj.getPassword())
                    .roles("USER") 
                    .build();    
        } else {
            throw new UsernameNotFoundException(email);
        }
    }

    public List<Winemaker> getAllWinemakers() {
        return repository.findAll();
    }

    public Winemaker getWinemakerByEmail(String email) {
        return repository.findByEmail(email).orElse(null); // Find winemaker by email
    }

    public Winemaker getWinemakerById(Integer id) {
        return repository.findById(id).orElse(null);
    }
}
