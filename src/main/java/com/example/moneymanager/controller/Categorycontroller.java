package com.example.moneymanager.controller;

import com.example.moneymanager.dto.Categorydto;
import com.example.moneymanager.entity.Category;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.CategoryRepo;
import com.example.moneymanager.service.Categoryservice;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/categories")

public class Categorycontroller {
    private final Categoryservice categoryservice;
    private final CategoryRepo repo;

    public Categorycontroller(Categoryservice categoryservice, CategoryRepo repo) {
        this.categoryservice = categoryservice;
        this.repo = repo;
    }
    @PostMapping("/save")
    public ResponseEntity<Categorydto> saveCategory(@RequestBody Categorydto categorydto){
        Categorydto savedcategory=categoryservice.savecategory(categorydto);
        return ResponseEntity.ok(savedcategory);
    }
    @GetMapping("/find-category")
    public ResponseEntity<List<Categorydto>> getCategoriesForCurrentProfile() {
        return ResponseEntity.ok(categoryservice.getCategoriesForCurrentProfile());
    }
    @GetMapping("/{type}")
    public List<Categorydto> getcategorybytype(@PathVariable String type){
        return categoryservice.getcategorybytype(type);
    }
    @PutMapping("/{categoryId}")
    public ResponseEntity<Categorydto> updatecategory(@PathVariable Long categoryId,@RequestBody Categorydto categorydto){
       Categorydto updated= categoryservice.updateCategory(categoryId,categorydto);
       return ResponseEntity.ok(updated);
    }


}
