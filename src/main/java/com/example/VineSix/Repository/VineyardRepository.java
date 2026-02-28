package com.example.VineSix.Repository;

import com.example.VineSix.Model.Vineyard;
import com.example.VineSix.Model.Winemaker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VineyardRepository extends JpaRepository<Vineyard, Integer> {
 List<Vineyard> findByWinemaker(Winemaker winemaker);

}