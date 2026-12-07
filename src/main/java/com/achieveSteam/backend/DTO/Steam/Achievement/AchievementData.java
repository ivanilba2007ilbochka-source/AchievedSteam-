package com.achieveSteam.backend.DTO.Steam.Achievement;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties (ignoreUnknown = true)
public record AchievementData(PlayerStats playerstats) {
}
