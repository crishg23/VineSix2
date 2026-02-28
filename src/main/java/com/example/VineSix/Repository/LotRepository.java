package com.example.VineSix.Repository;

import com.example.VineSix.Model.Lot;
import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotRepository extends JpaRepository<Lot, Integer> {
   List<Lot> findByVineyard(Vineyard vineyard);
   List<Lot> findByVineyard_Winemaker(Winemaker winemaker); 
} 