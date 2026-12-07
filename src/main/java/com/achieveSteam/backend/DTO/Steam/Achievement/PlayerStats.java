package com.achieveSteam.backend.DTO.Steam.Achievement;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties (ignoreUnknown = true)
public record PlayerStats (String steamId, String gameName, List<Achievements> achievements) {
}
