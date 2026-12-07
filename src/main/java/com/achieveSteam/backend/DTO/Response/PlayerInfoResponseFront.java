package com.achieveSteam.backend.DTO.Response;

public record PlayerInfoResponseFront(
        String name,
        String steamId,
        String avatarImgUrl,
        int totalGames,
        int startedGames,
        String topPlayedGameName,
        Long allPlaytimeMinutes,
        int unlockedAchieves,
        int platinumCheck,
        int goldCheck,
        int silverCheck,
        int bronzeCheck,
        int none
) {
}
