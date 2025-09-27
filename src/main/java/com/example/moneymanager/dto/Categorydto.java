package com.example.moneymanager.dto;

import com.example.moneymanager.entity.Profile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Categorydto {

    private Long id;
    private Long profileId;
    private String name;
    private String createdAt;
    private String updatedAt;
    private String type;
    private String icon;
    private Profile profile;
}
