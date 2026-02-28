package com.example.VineSix.Repository;

import com.example.VineSix.Model.LotAction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotActionRepository extends JpaRepository<LotAction, Integer> {
    //Find all actions for a specific lot
    List<LotAction> findByLot_LotId(Integer lotId);  
}