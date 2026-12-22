package com.achieveSteam.backend.DTO.Steam.Profile;

public record LevelRecord(Response response) {

    public record Response (Integer player_level) {}
}
