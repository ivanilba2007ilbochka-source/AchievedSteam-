package com.achieveSteam.backend.DTO.Steam.Profile;

import com.achieveSteam.backend.DTO.Steam.Profile.PlayerSteamResponse;
import java.util.List;

public record PlayerInfoResponse(List<PlayerSteamResponse> players) {
}
