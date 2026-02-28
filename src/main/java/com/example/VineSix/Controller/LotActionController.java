package com.example.VineSix.Controller;

import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Model.Lot;
import com.example.VineSix.Model.LotAction;

import com.example.VineSix.Service.LotService;
import com.example.VineSix.Service.LotActionService;
import com.example.VineSix.Service.WeatherService;
import com.example.VineSix.Service.WinemakerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Map;


@Controller
@RequestMapping("/lotInfo/{lotId}")

public class LotActionController {

    @Autowired
    private LotActionService lotActionService;

    @Autowired
    private LotService lotService;

    @Autowired
    private WinemakerService winemakerService;

    @Autowired
    private WeatherService weatherService;

    /* Display the lot information page*/
    @GetMapping
    public String getLotInfo(@PathVariable Integer lotId, Model model) {
        // Get the authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName();

        // Find the winemaker using the authenticated user's email
        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);
        if (winemaker == null) {
            return "redirect:/error"; // Redirect if winemaker not found
        }

        // Fetch the lot using the lotId
        Optional<Lot> lotOptional = lotService.getLotById(lotId);
        if (lotOptional.isEmpty()) {
            return "redirect:/error"; // Lot not found
        }

        Lot lot = lotOptional.get();

        // Check if the lot belongs to the logged in authenticated winemaker
        if (!lot.getVineyard().getWinemaker().equals(winemaker)) {
            return "redirect:/error";
        }

        // Fetch actions for the lot
        List<LotAction> actions = lotActionService.getActionsByLotId(lotId);

        model.addAttribute("lot", lot);
        model.addAttribute("actions", actions);
        return "lotInfo"; 
    }

    /*JSON endpoint to fetch lot actions*/
     
    @GetMapping("/actions")
    @ResponseBody
    public ResponseEntity<?> getLotActions(@PathVariable Integer lotId) {
     
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName();

        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);
        if (winemaker == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized"); // Unauthorized user
        }

        // Fetch the lot using the lotId
        Optional<Lot> lotOptional = lotService.getLotById(lotId);
        if (lotOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lot not found"); // Lot not found
        }

        Lot lot = lotOptional.get();

        // Check if the lot belongs to the logged-in winemaker
        if (!lot.getVineyard().getWinemaker().equals(winemaker)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized"); // Unauthorized access
        }

        // Fetch actions for the lot
        List<LotAction> actions = lotActionService.getActionsByLotId(lotId);

        // Return the list of actions as JSON
        return ResponseEntity.ok(actions); 
    }

    /* OpenWheather API */

    @GetMapping("/weather")
    @ResponseBody
    public ResponseEntity<?> getWeatherForLot(@PathVariable Integer lotId) {
        Optional<Lot> lotOptional = lotService.getLotById(lotId);

        if (lotOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lot not found");
        }

        Lot lot = lotOptional.get();
        double latitude = lot.getLatitude();
        double longitude = lot.getLongitude();

        try {
            // Fetch weather data from WeatherService
            Map<String, Object> weatherData = weatherService.getWeather(latitude, longitude);
            return ResponseEntity.ok(weatherData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching weather data");
        }
    }


    /**
     * Add a new action to a specific lot*/
     
    @PostMapping
    @ResponseBody
    public ResponseEntity<?> addLotAction(@PathVariable Integer lotId, @RequestBody LotAction lotAction) {
        try {
            Optional<Lot> lotOptional = lotService.getLotById(lotId);
            if (lotOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lot not found");
            }

            Lot lot = lotOptional.get();
            lotAction.setLot(lot); // Associate the action with the correct lot

            // Save the action
            LotAction savedAction = lotActionService.saveLotAction(lotAction);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAction);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while adding the action");
        }
    }

    @PutMapping("/actions/{actionId}")
    @ResponseBody
    public ResponseEntity<?> updateLotAction(
            @PathVariable Integer lotId,
            @PathVariable Integer actionId,
            @RequestBody LotAction updatedAction) {
        try {
            Optional<LotAction> existingActionOptional = lotActionService.getLotActionById(actionId);
            if (existingActionOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Action not found");
            }

            LotAction existingAction = existingActionOptional.get();
            
            // Check if action belongs to the correct lot
            if (!existingAction.getLot().getLotId().equals(lotId)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized access");
            }

            // Update lot action fields
            existingAction.setActionType(updatedAction.getActionType());
            existingAction.setDatePerformed(updatedAction.getDatePerformed());
            existingAction.setNotes(updatedAction.getNotes());

            // Save updated action
            LotAction savedAction = lotActionService.saveLotAction(existingAction);
            return ResponseEntity.ok(savedAction);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating the action");
        }
    }

    /*  Delete a lot action*/
    @DeleteMapping("/actions/{actionId}")
    @ResponseBody
    public ResponseEntity<?> deleteLotAction(@PathVariable Integer actionId, @PathVariable Integer lotId) {
        try {
            Optional<Lot> lotOptional = lotService.getLotById(lotId);
            if (lotOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lot not found");
            }
    
            // Check if the action belongs to a lot
            Optional<LotAction> actionOptional = lotActionService.getLotActionById(actionId);
            if (actionOptional.isEmpty() || !actionOptional.get().getLot().getLotId().equals(lotId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Action not found for the specified lot");
            }
    
            // Delete the action
            lotActionService.deleteLotAction(actionId);
            return ResponseEntity.ok("Action deleted successfully");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while deleting the action");
        }
    } 
}
