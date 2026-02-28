package com.example.VineSix.Model;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Winemaker { 
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    private String name;

    private String email;

    private String password;

    //Relationship between WINEMAKER and VINEYARD
    @OneToMany(mappedBy = "winemaker")
    @JsonManagedReference 
    private List<Vineyard> vineyards;

}

