package com.example.VineSix.Model;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class LotAction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer actionId;

    private String actionType;

    private LocalDate datePerformed;  

    //5000 char for notes
    @Column(length = 5000)
    private String notes;

    //Relationship between LOT and LOT ACTION
    @ManyToOne
    @JoinColumn(name = "lot_id", referencedColumnName = "lotId", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonBackReference
    private Lot lot;
    
}
