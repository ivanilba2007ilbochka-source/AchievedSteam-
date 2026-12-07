package com.achieveSteam.backend.DTO.Steam.Game;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SteamData(SteamResponse response){}
