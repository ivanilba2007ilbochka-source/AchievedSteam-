package com.achieveSteam.backend.Controllers;

import com.achieveSteam.backend.DTO.Response.AchievementListResponse;
import com.achieveSteam.backend.DTO.Response.GameProgressResponse;
import com.achieveSteam.backend.DTO.Response.PlayerInfoResponseFront;
import com.achieveSteam.backend.Services.PlayerProgressService;
import com.achieveSteam.backend.Services.PlayerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
public class SteamController {

    @Autowired
    private PlayerProgressService playerProgressService;

    @Autowired
    private PlayerService playerService;

    @GetMapping("/api/games")
    public List<GameProgressResponse> getGames(HttpSession session) {
        String steamId = getSteamId(session);
        return playerProgressService.getOwnedGames(steamId);
    }

    private String getSteamId(HttpSession session) {
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "First login with Steam");
        }

        String steamId = (String) session.getAttribute("steamId");
        if (steamId == null || steamId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "First login with Steam");
        }
        return steamId;
    }

    @PostMapping("/api/profile")
    public void firstEnter(HttpSession session) {
        String steamId = getSteamId(session);
        playerProgressService.FirstEnter(steamId);
    }

    @GetMapping("/api/profile")
    public PlayerInfoResponseFront getPlayer(HttpSession session) {
        String steamId = getSteamId(session);
        return playerService.getPlayer(steamId);
    }

    @GetMapping("/api/games/achievements/{appId}")
    public GameProgressResponse getAchievements(HttpSession session, @PathVariable Integer appId) {
        String steamId = getSteamId(session);
        return playerProgressService.getPlayerProgress(steamId, appId);
    }

    @GetMapping("/api/achievements")
    public AchievementListResponse getAllAchievements(HttpSession session) {
        String steamId = getSteamId(session);
        return playerProgressService.getAllAchievements(steamId);
    }

    @PostMapping("/api/profile/refresh")
    public void updateAll(HttpSession session) {
        String steamId = getSteamId(session);
        playerProgressService.Update(steamId);
    }
}