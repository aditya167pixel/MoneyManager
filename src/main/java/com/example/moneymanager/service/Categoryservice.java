package com.example.moneymanager.service;

import com.example.moneymanager.dto.Categorydto;
import com.example.moneymanager.entity.Category;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.CategoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Categoryservice {

    private final CategoryRepo repo;
    private final Profileservice service; // use Profileservice for profile fetching

    // save category
    public Categorydto savecategory(Categorydto categorydto){
        Profile profile = service.getcurrentprofile(); // ✅ fetch from Profileservice
        if (repo.existsByNameAndProfileId(categorydto.getName(), profile.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category with this name already exists");
        } else {
            Category newcategory = toEntity(categorydto, profile);
            newcategory = repo.save(newcategory);
            return toDto(newcategory);
        }
    }

    private Category toEntity(Categorydto categorydto, Profile profile){
        return Category.builder()
                .name(categorydto.getName())
                .icon(categorydto.getIcon())
                .type(categorydto.getType())
                .profile(profile)
                .build();
    }

    public Categorydto toDto(Category category){
        return Categorydto.builder()
                .id(category.getId())
                .profileId(category.getProfile() != null ? category.getProfile().getId() : null)
                .name(category.getName())
                .icon(category.getIcon())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .type(category.getType())
                .build();
    }

    public List<Categorydto> getCategoriesForCurrentProfile() {
        Profile profile = service.getcurrentprofile();
        List<Category> categories = repo.findByProfileId(profile.getId());

        return categories.stream()
                .map(this::toDto)
                .toList();
    }
    public List<Categorydto> getcategorybytype(String type){
        Profile profile=service.getcurrentprofile();
       List<Category> entities= repo.findByTypeAndProfileId(type, profile.getId());
       return entities.stream().map(this::toDto).toList();

    }
    public Categorydto updateCategory(Long categoryId,Categorydto dto){
        Profile profile=service.getcurrentprofile();
       Category existing= repo.findByIdAndProfileId(categoryId, profile.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
       existing.setName(dto.getName());
       existing.setIcon(dto.getIcon());
       existing=repo.save(existing);
       return  toDto(existing);
    }

}
