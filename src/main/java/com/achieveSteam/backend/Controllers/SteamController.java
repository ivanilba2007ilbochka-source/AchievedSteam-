package com.achieveSteam.backend.Controllers;

import com.achieveSteam.backend.DTO.Response.AchievementListResponse;
import com.achieveSteam.backend.DTO.Response.GameProgressResponse;
import com.achieveSteam.backend.DTO.Response.PlayerInfoResponseFront;
import com.achieveSteam.backend.DTO.Response.PlayerResponse;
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

    @GetMapping("/api/games/{steamId}")
    public List<GameProgressResponse> getGames(@PathVariable String steamId) {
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

    @GetMapping("/api/profile/{steamId}")
    public PlayerInfoResponseFront getPlayer(@PathVariable String steamId) {
        return playerService.getPlayer(steamId);
    }

    @PostMapping("/api/profiles/existing")
    public List<PlayerResponse> getExistingProfiles(@RequestBody List<String> steamIds) {
        return playerService.getExistingProfiles(steamIds);
    }

    @GetMapping("/api/me/profile")
    public PlayerInfoResponseFront getMyProfile(HttpSession session) {
        return playerService.getPlayer(getSteamId(session));
    }

    @GetMapping("/api/me/games")
    public List<GameProgressResponse> getMyGames(HttpSession session) {
        return playerProgressService.getOwnedGames(getSteamId(session));
    }

    @GetMapping("/api/me/achievements")
    public AchievementListResponse getMyAchievements(HttpSession session) {
        return playerProgressService.getAllAchievements(getSteamId(session));
    }

    @GetMapping("/api/games/achievements/{steamId}/{appId}")
    public GameProgressResponse getAchievements(@PathVariable String steamId, @PathVariable Integer appId){
        return playerProgressService.getPlayerProgress(steamId, appId);
    }

    @GetMapping("/api/achievements/{steamId}")
    public AchievementListResponse getAllAchievements(@PathVariable String steamId) {
        return playerProgressService.getAllAchievements(steamId);
    }

    @PostMapping("/api/CreateProfile/{steamId}")
    public void createPlayerProfile(@PathVariable String steamId){
        playerProgressService.FirstEnter(steamId);
    }

    @PostMapping("/api/profile/refresh")
    public void updateAll(HttpSession session) {
        String steamId = getSteamId(session);
        playerProgressService.Update(steamId);
    }
}