package com.achieveSteam.backend.DTO;

public record PlayerMetrics (
        int totalGames,
        String topPlayedGameName,
        Long allPlaytimeMinutes,
        int unlockedAchieves,
        int startedGames,
        int platinumCheck,
        int goldCheck,
        int silverCheck,
        int bronzeCheck,
        int none
){
}
