package com.achieveSteam.backend.DTO.Steam.Schema;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record SchemaAchievements(String name, String icon, String icongray) {
}
