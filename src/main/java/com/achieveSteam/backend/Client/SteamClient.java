package com.achieveSteam.backend.Client;
import java.util.*;

import com.achieveSteam.backend.DTO.Steam.Achievement.AchievementData;
import com.achieveSteam.backend.DTO.Steam.Achievement.Achievements;
import com.achieveSteam.backend.DTO.Steam.Achievement.GlobalAchievementPercentageForAppRecord;
import com.achieveSteam.backend.DTO.Steam.Game.Game;
import com.achieveSteam.backend.DTO.Steam.Profile.FriendListResponse;
import com.achieveSteam.backend.DTO.Steam.Profile.LevelRecord;
import com.achieveSteam.backend.DTO.Steam.Profile.PlayerInfoResponseReal;
import com.achieveSteam.backend.DTO.Steam.Profile.PlayerSteamResponse;
import com.achieveSteam.backend.DTO.Steam.Schema.AvailableGameStats;
import com.achieveSteam.backend.DTO.Steam.Schema.SchemaAchievements;
import com.achieveSteam.backend.DTO.Steam.Schema.SchemaResponse;
import com.achieveSteam.backend.DTO.Steam.Game.SteamData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

@Service
public class SteamClient {

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${steam.api.key}")
    private String STEAM_KEY;

    public List<Game> getGames(@PathVariable String steamId) {

        String steamUrl = "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/?key="
                + STEAM_KEY
                + "&steamid=" + steamId
                + "&include_played_free_games=true"
                + "&include_appinfo=true"
                + "&format=json";

        RestTemplate restTemplate = new RestTemplate();

        try{
            SteamData steamResponse = restTemplate.getForObject(steamUrl, SteamData.class);

            if (steamResponse != null && steamResponse.response()!= null){
                return steamResponse.response().games();
            }
            throw new IllegalStateException("Steam API повернув порожню відповідь getGames для steamId " + steamId);
        } catch (Exception e) {
            System.err.println("Помилка завантаження ачівок: " + e.getMessage());
            throw new IllegalStateException("Не вдалося завантажити ігри Steam для " + steamId, e);
        }
    }

    public GlobalAchievementPercentageForAppRecord getAchievementPercent(Integer appId){
        String steamURL =
                "https://api.steampowered.com/ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/?gameid=" + appId +"&format=json";

        RestTemplate restTemplate = new RestTemplate();

        try{
            GlobalAchievementPercentageForAppRecord achievementPercent =
                    restTemplate.getForObject(steamURL,
                            GlobalAchievementPercentageForAppRecord.class);
            if (achievementPercent != null){
                return achievementPercent;
            }

            throw new IllegalStateException(
                    "Steam API couldnt manage to return achievement percent");
        }

        catch (HttpClientErrorException.Forbidden e){
            return new GlobalAchievementPercentageForAppRecord(
                        new GlobalAchievementPercentageForAppRecord.achievementpercentages(List.of())
            );
        }

        catch (Exception e){
            System.err.println("Achievement percentage loading error: " + e.getMessage());
            throw new IllegalStateException("Didnt load achievement percentage for: " + appId, e);
        }
    }

    public FriendsListResult getFriendsList(String steamId){
        String steamUrl =
                "https://api.steampowered.com/ISteamUser/GetFriendList/v0001/" +
                        "?key=" + STEAM_KEY + "&steamid=" + steamId + "&relationship=friend";

        RestTemplate restTemplate = new RestTemplate();

        try{
            FriendListResponse friendListResponse = restTemplate.getForObject(steamUrl, FriendListResponse.class);

            if(friendListResponse != null & friendListResponse.friendslist() != null & friendListResponse.friendslist().friends() != null){
                return new FriendsListResult(friendListResponse.friendslist().friends(), true);
            }
            throw new IllegalStateException("Steam API не зміг повернути список друзів");
        }
        catch(HttpClientErrorException.Unauthorized e){
            return new FriendsListResult(List.of(), false);
        }
        catch(Exception e){
            System.err.println("Помилка завантаження друзів: " + e.getMessage());
            throw new IllegalStateException("Не вдалося завантажити друзів з Steam для " + steamId, e);

        }
    }

    public record FriendsListResult(List<FriendListResponse.Friends> friends, boolean available) {
    }

    public int getPlayerLevel(@PathVariable String steamId){
        String steamUrl = "https://api.steampowered.com/IPlayerService/GetSteamLevel/v1/?key=" + STEAM_KEY +
                "&steamid=" + steamId;

        RestTemplate restTemplate = new RestTemplate();

        LevelRecord record = restTemplate.getForObject(steamUrl, LevelRecord.class);

        if (record == null){
            throw new IllegalStateException("We didnt find player level by thid id");
        }

        return record.response().player_level();
    }

    public PlayerSteamResponse getPlayerInfo(@PathVariable String steamId){

        String steamUrl = "https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v0002/?key=" + STEAM_KEY +
                "&steamids=" + steamId;

        RestTemplate restTemplate = new RestTemplate();

        try {
            PlayerInfoResponseReal steamResponse = restTemplate.getForObject(steamUrl, PlayerInfoResponseReal.class);

            if (steamResponse != null
                    && steamResponse.response() != null
                    && steamResponse.response().players() != null) {
                return steamResponse.response().players().stream()
                        .filter(player -> steamId.equals(player.steamid()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException(
                                "Гравця з steamId " + steamId + " не знайдено у відповіді Steam"
                        ));
            }
            throw new IllegalStateException("Steam API повернув порожню відповідь для steamId " + steamId);
        }catch (Exception e){
            System.err.println("Помилка завантаження гравця: " + e.getMessage());
            throw new IllegalStateException("Не вдалося завантажити профіль Steam для " + steamId, e);
        }
    }

    public List<Achievements> getAchievements(@PathVariable String steamId, @PathVariable Integer appId) {

        String steamUrl = "https://api.steampowered.com/ISteamUserStats/GetPlayerAchievements/v1/?key=" + STEAM_KEY + "&steamid=" + steamId + "&appid=" + appId + "&l=ukrainian";

        RestTemplate restTemplate = new RestTemplate();

        try {
            AchievementData achieveResponse = restTemplate.getForObject(steamUrl, AchievementData.class);

            if (achieveResponse != null && achieveResponse.playerstats() != null) {
                return achieveResponse.playerstats().achievements();
            }
            throw new IllegalStateException("Steam API повернув порожню відповідь getAchievements для steamId " + steamId);
        }
        catch (HttpClientErrorException.BadRequest e){
            return List.of();
        }
        catch (Exception e) {
            System.err.println("Помилка завантаження ачівок: " + e.getMessage());
            throw new IllegalStateException("Не вдалося завантажити ачівки Steam для " + steamId, e);
        }
    }

    public static class NoGameStatsException extends RuntimeException {
        public NoGameStatsException(Integer appId, Throwable cause) {
            super("Steam app " + appId + " has no stats", cause);
        }
    }

    public List<SchemaAchievements> getSchema(@PathVariable Integer appId) {
        String steamUrl = "https://api.steampowered.com/ISteamUserStats/GetSchemaForGame/v2/?key=" + STEAM_KEY + "&appid=" + appId + "&l=ukrainian";
        RestTemplate restTemplate = new RestTemplate();
        try {
            SchemaResponse schemaResponse = restTemplate.getForObject(steamUrl, SchemaResponse.class);

            if (schemaResponse == null || schemaResponse.game() == null){
                return List.of();
            }

            AvailableGameStats stats = schemaResponse.game().availableGameStats();
            if (stats == null || stats.achievements() == null){
                return List.of();
            }

            return stats.achievements();
        } catch (Exception e) {
            System.err.println("Помилка завантаження ачівок: " + e.getMessage());
            throw new IllegalStateException("Не вдалося завантажити Schema-ачівки Steam для " + appId, e);

        }
    }



}
