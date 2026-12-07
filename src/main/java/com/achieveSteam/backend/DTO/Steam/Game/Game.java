package com.achieveSteam.backend.DTO.Steam.Game;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Game(Integer appid, String name, Long playtime_forever, String img_icon_url) {
}
