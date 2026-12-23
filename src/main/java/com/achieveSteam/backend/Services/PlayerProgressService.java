package com.achieveSteam.backend.Services;

import com.achieveSteam.backend.DTO.Response.*;
import com.achieveSteam.backend.DTO.Steam.Game.Game;
import com.achieveSteam.backend.DTO.Steam.Achievement.Achievements;
import com.achieveSteam.backend.Entities.GameEntity;
import com.achieveSteam.backend.Entities.PlayerEntity;
import com.achieveSteam.backend.DTO.Steam.Schema.SchemaAchievements;
import com.achieveSteam.backend.Entities.PlayerProgressEntity;
import com.achieveSteam.backend.Entities.Repos.GameRepository;
import com.achieveSteam.backend.Entities.Repos.PlayerProgressRepository;
import com.achieveSteam.backend.Entities.Repos.PlayerRepository;
import com.achieveSteam.backend.Client.SteamClient;
import com.achieveSteam.backend.Enum.Tier;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PlayerProgressService {

    @Autowired
    private PlayerProgressRepository playerProgressRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private SteamClient steamClient;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private PlayerRepository playerRepository;

    @Transactional
    public List<GameProgressResponse> getOwnedGames(String steamId) {
        if (!playerRepository.findById(steamId).isPresent()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enter your steamId first!");
        }
        List<PlayerProgressEntity> progress = playerProgressRepository.findByPlayerSteamId(steamId);

        return progress.stream()
                .map(this::toGameProgressResponse)
                .toList();
    }

    public GameProgressResponse getPlayerProgress(String steamId, Integer appId) {
        PlayerProgressEntity entity = playerProgressRepository.findByPlayerSteamIdAndGameAppId(steamId, appId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enter your steamId first!"));

        return toGameProgressResponse(entity);
    }

    public AchievementListResponse getAllAchievements (String steamId){
        if (!playerRepository.findById(steamId).isPresent()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enter your steamId first!");
        }
        List<PlayerProgressEntity> progress = playerProgressRepository.findByPlayerSteamId(steamId);
        List<FinalAchievements> response = new ArrayList<>();

        for (PlayerProgressEntity progressEntity : progress){

            var achievements = progressEntity.getAchievements();

            if (achievements == null || achievements.isEmpty()){
                continue;
            }
                    achievements.stream()
                    .filter(p -> p.achieved())
                    .forEach(response::add);
        }

        return new AchievementListResponse(response);
    }


    private GameProgressResponse toGameProgressResponse(PlayerProgressEntity progress) {
        GameEntity game = progress.getGame();
        GameResponse gameResponse = new GameResponse(
                game.getAppId(),
                game.getName(),
                game.getImgIconUrl()
        );

        return new GameProgressResponse(
                gameResponse,
                progress.getPlaytimeForever(),
                progress.getTier(),
                progress.getAchievements()
        );
    }

    public List<FinalAchievements> getFinalAchievement(String steamId, Integer appId) {

        Map<String, Double> percentByApiName = new HashMap<>();
        try{
            var globalPercentage = steamClient.getAchievementPercent(appId);

            if (globalPercentage != null && globalPercentage.achievementpercentages() != null){
                var percentages = globalPercentage.achievementpercentages().achievements();

                if (percentages != null){
                    for(var percentage : percentages){
                        percentByApiName.put(percentage.name(), percentage.percent());
                    }
                }
            }
        } catch(IllegalStateException e){
            System.err.println("Achievement percentage loading error while executing function: " + e.getMessage());
        }

        try{
            List<Achievements> achievementsList = steamClient.getAchievements(steamId, appId);
            List<SchemaAchievements> schemaAchievementsList = steamClient.getSchema(appId);

            Map<String, SchemaAchievements> iconMap = new HashMap<>();
            for (SchemaAchievements s : schemaAchievementsList) {
                iconMap.put(s.name(), s);
            }

            List<FinalAchievements> result = new ArrayList<>();

            for (Achievements a : achievementsList) {
                SchemaAchievements schema = iconMap.get(a.apiname());

                String iconURL = "";
                if (schema != null) {
                    if (a.achieved()) {
                        iconURL = schema.icon();
                    } else {
                        iconURL = schema.icongray();
                    }
                }
                Double globalPercent = percentByApiName.get(a.apiname());
                result.add(new FinalAchievements(
                        a.apiname(),
                        a.name(),
                        a.description(),
                        a.achieved(),
                        iconURL,
                        globalPercent));
            }

            return result;
        } catch (Exception e){
            System.err.println("Error: " + e.getMessage());
            return List.of();
        }

    }



    private int getUnlockedAchieves(List<FinalAchievements> achievements) {
        int count = 0;
        for (int i = 0; i < achievements.size(); i ++){
            if (achievements.get(i).achieved()){
                count++;
            }
        }
        return count;
    }


    public Tier getTier (int unlockedAchieves, int totalAchieves) {

        if (totalAchieves == 0) {
            return Tier.None;
        }

        long percentage = Math.round((unlockedAchieves * 100) / totalAchieves);

        if (percentage == 100) {
            return Tier.Platinum;
        }
        else if (percentage < 100 && percentage >= 85){
            return Tier.Gold;
        }
        else if (percentage >= 75 && percentage < 85) {
            return Tier.Silver;
        } else if (percentage >= 50 && percentage < 75) {
            return Tier.Bronze;
        } else {
            return Tier.None;
        }


    }

    public GameEntity getGame (Game game){
        return gameRepository.findByAppId(game.appid())
                .orElseGet(() -> gameRepository.save(new GameEntity(
                        game.appid(),
                        game.name(),
                        game.img_icon_url()
                )));
    }

    public void CreateProgress (String steamId){
        PlayerEntity player = playerService.GETplayer(steamId);
        List<Game> games = steamClient.getGames(steamId);

        for (Game game : games){
            List<FinalAchievements> achievements = getFinalAchievement(steamId, game.appid());
            String tier = getTier(getUnlockedAchieves(achievements), achievements.size()).toString();
            GameEntity gameEntity = getGame(game);
            playerProgressRepository.save(new PlayerProgressEntity(
                    player,
                    gameEntity,
                    game.playtime_forever(),
                    tier,
                    achievements
            ))
;        }
    }

    @Transactional
    public void FirstEnter (String steamId){

        if (playerRepository.findById(steamId).isPresent())
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Player allready exists"
            );

        playerService.CreatePlayer(steamId);
        CreateProgress(steamId);

    }

    @Transactional
    public void Update (String steamId){
        List<PlayerProgressEntity> progress = playerProgressRepository.findByPlayerSteamId(steamId);
        List<Game> games = steamClient.getGames(steamId);
        for(Game game : games){
            Optional<PlayerProgressEntity> existingProgress = progress.stream()
                    .filter(p -> p.getGame().getAppId().equals(game.appid()))
                    .findFirst();

            String tier;
            int unlocked = 0;



            if (existingProgress.isEmpty()) {
                CreateProgress(steamId);
                continue;
            }


            if(existingProgress.get().getPlaytimeForever() < game.playtime_forever()){
                existingProgress.get().setPlaytimeForever(game.playtime_forever());
            }

            existingProgress.get().setAchievements(getFinalAchievement(steamId, game.appid()));
            unlocked = getUnlockedAchieves(existingProgress.get().getAchievements());
            tier = getTier(unlocked, existingProgress.get().getAchievements().size()).toString();
            existingProgress.get().setTier(tier);

        }

    }
}
