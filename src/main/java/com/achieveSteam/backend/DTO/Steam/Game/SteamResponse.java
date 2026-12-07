package com.achieveSteam.backend.DTO.Steam.Game;

import com.achieveSteam.backend.DTO.Steam.Game.Game;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SteamResponse(int game_count, List<Game> games) {
}
