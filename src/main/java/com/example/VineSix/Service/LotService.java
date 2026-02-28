package com.example.VineSix.Service;

import com.example.VineSix.Model.Lot;
import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Repository.LotRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class LotService {

    @Autowired
    private LotRepository lotRepository;

    // Save a new lot 
    public Lot saveLot(Lot lot) {
        return lotRepository.save(lot);  
    }

    public List<Lot> getAllLots() {
        return lotRepository.findAll();
    }

    // Get a lot by ID
    public Optional<Lot> getLotById(Integer lotId) {
        return lotRepository.findById(lotId);  
    }

    // Get all lots for a specific winemaker
    public List<Lot> getAllLotsByWinemaker(Winemaker winemaker) {
        return lotRepository.findByVineyard_Winemaker(winemaker);  
    }

    // Delete a lot by its ID
    public void deleteLot(Integer lotId) {
        if (lotRepository.existsById(lotId)) {
            lotRepository.deleteById(lotId);
        } else {
            throw new IllegalArgumentException("Lot not found with ID: " + lotId);
        }
    }
    // Get all lots for a specific vineyard
    public List<Lot> getAllLotsByVineyard(Vineyard vineyard) {
        return lotRepository.findByVineyard(vineyard);
    }

    public Lot updateLotLocation(Lot lot, Double latitude, Double longitude) {
        lot.setLatitude(latitude);
        lot.setLongitude(longitude);
        return lotRepository.save(lot);
    }
}