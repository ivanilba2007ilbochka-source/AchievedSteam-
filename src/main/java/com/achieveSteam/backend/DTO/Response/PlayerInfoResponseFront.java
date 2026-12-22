package com.achieveSteam.backend.DTO.Response;

import com.achieveSteam.backend.DTO.Steam.Profile.FriendListResponse;

import java.util.List;

public record PlayerInfoResponseFront(
        String name,
        String steamId,
        String avatarImgUrl,
        int totalGames,
        int startedGames,
        String topPlayedGameName,
        Long allPlaytimeMinutes,
        int level,
        int unlockedAchieves,
        int platinumCheck,
        int goldCheck,
        int silverCheck,
        int bronzeCheck,
        int none,
        List<FriendListResponse.Friends> friends,
        boolean friendsListAvailable
) {
}
