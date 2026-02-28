package com.example.VineSix.Model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Vineyard { 

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer vineyardId;

    private String location;

    private Integer totalSize;

    private String vineyardName;

    //Relationship between VINEYARD and LOT
    @OneToMany(mappedBy = "vineyard")
    @JsonManagedReference 
    private List<Lot> lots;

    //Relationship between VINEYARD and WINEMAKER
    @ManyToOne
    @JsonBackReference 
    @JoinColumn(name = "winemaker_id", referencedColumnName = "id")
    private Winemaker winemaker;

}

  
