package com.achieveSteam.backend.DTO.Steam.Achievement;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GlobalAchievementPercentageForAppRecord(achievementpercentages achievementpercentages) {

    public record achievementpercentages (List<achievements> achievements){

    }

    public record achievements(
            String name,
            Double percent
    ){}
}
