package com.example.wardrobe.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.wardrobe.entity.Clothing;

public interface ClothingRepository
        extends JpaRepository<Clothing, Long> {

    List<Clothing> findByOwnerEmail(String ownerEmail);

    Optional<Clothing> findByIdAndOwnerEmail(
            Long id, String ownerEmail);
}