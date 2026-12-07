package com.achieveSteam.backend.DTO.Steam.Profile;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record PlayerSteamResponse(
        String steamid,
        int communityvisibilitystate,
        String personaname,
        String avatar,
        String avatarfull
) {
}
