package com.achieveSteam.backend.DTO.Steam.Schema;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record AvailableGameStats(List<SchemaAchievements> achievements) {
}
