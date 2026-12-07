package com.achieveSteam.backend.Entities;

import com.achieveSteam.backend.DTO.Response.FinalAchievements;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "progress")
public class PlayerProgressEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_steam_id", nullable = false)
    private PlayerEntity player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private GameEntity game;

    private Long playtimeForever;

    private String tier;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<FinalAchievements> achievements = new ArrayList<>();

    public PlayerProgressEntity() {}

    public PlayerProgressEntity(PlayerEntity player, GameEntity game, Long playtimeForever, String tier, List<FinalAchievements> achievements) {
        this.player = player;
        this.game = game;
        this.tier = tier;
        this.playtimeForever = playtimeForever;
        this.achievements = achievements != null ? achievements : new ArrayList<>();
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(PlayerEntity player) {
        this.player = player;
    }

    public GameEntity getGame() {
        return game;
    }

    public void setGame(GameEntity game) {
        this.game = game;
    }

    public String getTier (){
        return tier;
    }

    public void setTier(String tier){
        this.tier = tier;
    }

    public Long getPlaytimeForever() {
        return playtimeForever;
    }

    public void setPlaytimeForever(Long playtimeForever) {
        this.playtimeForever = playtimeForever;
    }

    public List<FinalAchievements> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<FinalAchievements> achievements) {
        this.achievements = achievements;
    }
}
