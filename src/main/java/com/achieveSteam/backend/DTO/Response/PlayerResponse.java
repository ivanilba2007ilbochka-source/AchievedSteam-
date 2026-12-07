package com.achieveSteam.backend.DTO.Response;

public record PlayerResponse(
        String name,
        String avatarImgUrl,
        String steamId
) {
}
