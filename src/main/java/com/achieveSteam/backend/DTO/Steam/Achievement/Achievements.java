package com.achieveSteam.backend.DTO.Steam.Achievement;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties (ignoreUnknown = true)
public record Achievements(String apiname, boolean achieved, Integer unlocktime, String name, String description) {
}
