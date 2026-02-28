package com.example.VineSix.Model;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Lot { 

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer lotId;

    private String location;

    private Integer size;

    private String grapeType;

    private String lotName;

    //Stablish relationship between LOT and VINEYARD entiites
    @ManyToOne
    @JoinColumn(name = "vineyard_id", referencedColumnName = "vineyardId", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonBackReference 
    private Vineyard vineyard;

    //Add columns for latitude and longitude values retrieved form Google maps
    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    //Stablish relationship between LOT and LOT Action. Cascade for deletion
    @OneToMany(mappedBy = "lot",cascade = CascadeType.ALL, orphanRemoval = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonManagedReference 
    private List<LotAction> lotaction;
    
}


