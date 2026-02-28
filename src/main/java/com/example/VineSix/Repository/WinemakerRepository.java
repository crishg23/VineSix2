package com.example.VineSix.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.VineSix.Model.Winemaker;

@Repository
public interface WinemakerRepository extends JpaRepository<Winemaker, Long>{
    
    Optional<Winemaker> findByEmail(String email);
    Optional<Winemaker> findById(Integer id);    
}

