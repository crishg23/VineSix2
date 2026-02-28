package com.example.VineSix.Service;

import com.example.VineSix.Model.Lot;
import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Repository.LotRepository;
import com.example.VineSix.Repository.VineyardRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class VineyardService {

    @Autowired
    private VineyardRepository vineyardRepository;

    @Autowired
    private LotRepository lotRepository;


    // Get all vineyards for the logged-in winemaker 
    public List<Vineyard> getVineyardsByWinemaker(Winemaker winemaker) {
        return vineyardRepository.findByWinemaker(winemaker);
    }

    //save the vineyard in the database
    public Vineyard createVineyard(Vineyard vineyard) {
        return vineyardRepository.save(vineyard);
    }

    //Get all vineyards
    public List<Vineyard> getAllVineyards() {
        return vineyardRepository.findAll();
    }

    // Get a vineyard by its ID
    public Vineyard getVineyardById(Integer vineyardId) {
        return vineyardRepository.findById(vineyardId).orElse(null);  
    }

     // Get the lots associated with a specific vineyard
     public List<Lot> getLotsByVineyard(Vineyard vineyard) {
        return lotRepository.findByVineyard(vineyard);  
    }

     // Get all lots for a specific winemaker
     public List<Lot> getAllLotsByWinemaker(Winemaker winemaker) {
        return lotRepository.findByVineyard_Winemaker(winemaker); 
    }

    // Save lot to the database
    public Lot saveLot(Lot lot) {
        return lotRepository.save(lot);
    }

    public void deleteVineyard(Integer vineyardId) {  
        // Check if the vineyard exists
        if (vineyardRepository.existsById(vineyardId)) {
            vineyardRepository.deleteById(vineyardId);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vineyard not found with id " + vineyardId);
        }
    }
}