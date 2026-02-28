package com.example.VineSix.Controller;

import com.example.VineSix.Model.Lot;
import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;

import com.example.VineSix.Service.LotService;
import com.example.VineSix.Service.VineyardService;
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

@Controller
@RequestMapping("/myLots")
public class LotController {

    @Autowired
    private LotService lotService;

    @Autowired
    private VineyardService vineyardService;

    @Autowired
    private WinemakerService winemakerService;

    /* Display the page with vineyard dropdown and lots for the logged-in user*/
    @GetMapping
    public String showMyLotsPage(Model model) {
        // Get the currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName(); 

        // Find the winemaker using the logged-in user's email
        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);

        // Get the vineyards associated with the winemaker
        List<Vineyard> vineyards = vineyardService.getVineyardsByWinemaker(winemaker);

        // Add the vineyards to the model
        model.addAttribute("vineyards", vineyards);

        return "myLots";  // Return the view for the /myLots page
    }

    /*Fetch lots for a specific vineyard via AJAX*/
    @GetMapping("/{vineyardId}/lots")
    @ResponseBody
    public ResponseEntity<List<Lot>> getLotsByVineyard(@PathVariable Integer vineyardId) {
        Vineyard vineyard = vineyardService.getVineyardById(vineyardId);
        if (vineyard == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<Lot> lots = lotService.getAllLotsByVineyard(vineyard);  
        return ResponseEntity.ok(lots); 
    }

    /* Create a new Lot */
    @PostMapping
    @ResponseBody
    public Lot createLot(@RequestBody Lot lot) {
        try {
            if (lot.getVineyard() != null && lot.getVineyard().getVineyardId() != null) {
                Vineyard vineyard = vineyardService.getVineyardById(lot.getVineyard().getVineyardId());
                // Set the vineyard to the lot
                lot.setVineyard(vineyard);  
    
                // Log the google maps coordinates
                System.out.println("Latitude: " + lot.getLatitude());
                System.out.println("Longitude: " + lot.getLongitude());
    
                Lot savedLot = lotService.saveLot(lot);  
                return savedLot;
            } else {
                throw new IllegalArgumentException("Vineyard information is missing.");
            }
        } catch (Exception e) {
            e.printStackTrace(); 
            return null; 
        }
    }

    /* Handle the deletion of a Lot by its ID*/
    @DeleteMapping("/{lotId}")
    @ResponseBody
    public ResponseEntity<Void> deleteLot(@PathVariable Integer lotId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInEmail = authentication.getName();
    
            // Use Optional to safely handle null values
            Optional<Lot> optionalLot = lotService.getLotById(lotId);
    
            
            if (optionalLot.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
    
            Lot lot = optionalLot.get();
            Vineyard vineyard = lot.getVineyard();
            Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);
    
            if (vineyard == null || !vineyard.getWinemaker().equals(winemaker)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
    
            // Delete the lot
            lotService.deleteLot(lotId);
            return ResponseEntity.ok().build(); 
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); 
        }
    }  
}
