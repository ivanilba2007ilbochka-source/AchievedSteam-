package com.achieveSteam.backend.DTO.Response;

import java.util.List;

public record AchievementListResponse(
        List<FinalAchievements> achieves
) {
}
