package com.achieveSteam.backend.Services;
import com.achieveSteam.backend.Client.SteamClient;
import com.achieveSteam.backend.DTO.Steam.Profile.LevelRecord;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.achieveSteam.backend.DTO.PlayerMetrics;
import com.achieveSteam.backend.DTO.Response.FinalAchievements;
import com.achieveSteam.backend.DTO.Response.PlayerInfoResponseFront;
import com.achieveSteam.backend.DTO.Response.PlayerResponse;
import com.achieveSteam.backend.DTO.Steam.Profile.PlayerSteamResponse;
import com.achieveSteam.backend.Entities.PlayerEntity;
import com.achieveSteam.backend.Entities.PlayerProgressEntity;
import com.achieveSteam.backend.Entities.Repos.PlayerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PlayerService {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private SteamClient steamClient;


    public void CreatePlayer(String steamId) {

                    PlayerSteamResponse steamPlayer = steamClient.getPlayerInfo(steamId);
        int level = steamClient.getPlayerLevel(steamId);

                    PlayerEntity newPlayer = new PlayerEntity(
                            steamId,
                            steamPlayer.personaname(),
                            level,
                            steamPlayer.avatarfull() != null
                                    ? steamPlayer.avatarfull()
                                    : steamPlayer.avatar()
                    );
                    playerRepository.save(newPlayer);
    }

    public PlayerEntity GETplayer (String steamId) {
        return playerRepository.findBySteamId(steamId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "We couldnt manage to find player by this ID"
                ));
    }

    public List<PlayerResponse> getExistingProfiles(List<String> steamIds) {
        return playerRepository.findAllBySteamIdIn(steamIds).stream()
                .map(player -> new PlayerResponse(
                        player.getName(),
                        player.getAvaterImgUrl(),
                        player.getSteamId()
                ))
                .toList();
    }



    @Transactional
    public PlayerInfoResponseFront getPlayer (String steamId){
        PlayerEntity player = GETplayer(steamId);

        PlayerMetrics metrics = calculateMetrics(player);

        SteamClient.FriendsListResult friendsResult = steamClient.getFriendsList(steamId);

        return new PlayerInfoResponseFront(
                player.getName(),
                player.getSteamId(),
                player.getAvaterImgUrl(),
                metrics.totalGames(),
                metrics.startedGames(),
                metrics.topPlayedGameName(),
                metrics.allPlaytimeMinutes(),
                player.getPlayerLevel(),
                metrics.unlockedAchieves(),
                metrics.platinumCheck(),
                metrics.goldCheck(),
                metrics.silverCheck(),
                metrics.bronzeCheck(),
                metrics.none(),
                friendsResult.friends(),
                friendsResult.available()
        );
    }

    private PlayerMetrics calculateMetrics(PlayerEntity player){
        List<PlayerProgressEntity> progresses = player.getGameProgress();

        int totalGames = progresses.size();

        String topGameName = progresses.stream()
                .max(Comparator.comparingLong(p -> p.getPlaytimeForever() == null ? 0L : p.getPlaytimeForever()
                ))
                .map(p-> p.getGame().getName())
                .orElse(null);


        Long allPlaytimeMinutes = progresses.stream()
                .mapToLong(p -> p.getPlaytimeForever() == null ? 0L : p.getPlaytimeForever())
                .sum();

        int startedGames = Math.toIntExact(progresses.stream()
                .filter(p -> p.getPlaytimeForever() != null && p.getPlaytimeForever() > 30)
                .count());

        int unlockedAchieves = 0;
        int gold = 0;
        int platinum = 0;
        int bronze = 0;
        int silver = 0;
        int none = 0;

        for(PlayerProgressEntity progress : progresses){
            List<FinalAchievements> achieves = progress.getAchievements();
            unlockedAchieves += getUnlockedAchieves(achieves);

            String tierResp = progress.getTier();

            switch(tierResp){
                case "Platinum" -> platinum++;
                case "Gold" -> gold++;
                case "Silver" -> silver++;
                case "Bronze" -> bronze++;
                case "None" -> none++;
            }
        }

        return new PlayerMetrics(
                totalGames,
                topGameName,
                allPlaytimeMinutes,
                unlockedAchieves,
                startedGames,
                platinum,
                gold,
                silver,
                bronze,
                none
        );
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
}
