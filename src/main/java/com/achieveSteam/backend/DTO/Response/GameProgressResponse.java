package com.achieveSteam.backend.DTO.Response;

import java.util.List;

public record
GameProgressResponse (
GameResponse game,
Long playtimeForever,
String tier,
List<FinalAchievements> achievements
){
}
