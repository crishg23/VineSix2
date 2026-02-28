package com.example.VineSix.Controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;
import com.example.VineSix.Service.VineyardService;
import com.example.VineSix.Service.WinemakerService;

@Controller
@RequestMapping("/myVineyard")
public class VineyardController {

    @Autowired
    private VineyardService vineyardService;

    @Autowired
    private WinemakerService winemakerService; 

    /*Display all vineyards */
    @GetMapping
    public String showMyVineyardPage(Model model) {
        // Get the currently authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName(); 
 
        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);
 
        // Get the vineyards associated with the winemaker
        List<Vineyard> vineyards = vineyardService.getVineyardsByWinemaker(winemaker);
         
        // Add the vineyards to the model
        model.addAttribute("vineyard", new Vineyard());
        model.addAttribute("vineyards", vineyards);  // Add an empty vineyard object for the form
 
        return "myVineyard";
    }
 
    /* Form submission to create vineyard*/
    @PostMapping
    public ResponseEntity<Vineyard> createVineyard(@ModelAttribute Vineyard vineyard) {
     
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName();  

        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);

        // Set the winemaker to the vineyard
        vineyard.setWinemaker(winemaker);
         
        // Save the vineyard to the database
        Vineyard savedVineyard = vineyardService.createVineyard(vineyard);
         
        // Return the created vineyard as JSON response
        return ResponseEntity.ok(savedVineyard); 
    }

    /* Vineyard deletion*/
    @DeleteMapping
    public ResponseEntity<Void> deleteVineyard(@RequestBody Map<String, Integer> body) {
        Integer vineyardId = body.get("vineyardId");
        if (vineyardId == null) {
            return ResponseEntity.status(400).build();  
        }
  
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInEmail = authentication.getName();
  
        Winemaker winemaker = winemakerService.getWinemakerByEmail(loggedInEmail);
        Vineyard vineyard = vineyardService.getVineyardById(vineyardId);
  
        if (vineyard == null || !vineyard.getWinemaker().equals(winemaker)) {
            return ResponseEntity.status(403).build();  
        }
  
        // Delete the vineyard
        vineyardService.deleteVineyard(vineyardId); 
  
        return ResponseEntity.ok().build();
    }
}


    

