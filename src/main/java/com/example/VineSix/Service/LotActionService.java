package com.example.VineSix.Service;

import com.example.VineSix.Model.LotAction;
import com.example.VineSix.Repository.LotActionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LotActionService {

    @Autowired
    private LotActionRepository lotActionRepository;

    // Save a new Lot Action
    public LotAction saveLotAction(LotAction lotAction) {
        if (lotAction.getActionType() == null || lotAction.getDatePerformed() == null) {
            throw new IllegalArgumentException("ActionType and DatePerformed are required");
        }
        return lotActionRepository.save(lotAction);
    }

    // Get all the actions for a specific lot
    public List<LotAction> getActionsByLotId(Integer lotId) {
        return lotActionRepository.findByLot_LotId(lotId);
    }

    // Get a specific action by ID
    public Optional<LotAction> getLotActionById(Integer actionId) {
        return lotActionRepository.findById(actionId);
    }

    // Delete a lot action by ID
    public void deleteLotAction(Integer actionId) {
        if (lotActionRepository.existsById(actionId)) {
            lotActionRepository.deleteById(actionId);
        } else {
            throw new IllegalArgumentException("Action not found with ID: " + actionId);
        }
    }
}