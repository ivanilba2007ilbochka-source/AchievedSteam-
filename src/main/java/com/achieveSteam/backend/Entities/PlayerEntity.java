package com.achieveSteam.backend.Entities;


import jakarta.persistence.*;


import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "players")
public class PlayerEntity {

    @Id
    @Column(name = "steam_id", nullable = false, unique = true)
    private String steamId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "avatar_img_url", nullable = false)
    private String avatarImgUrl;

    @Column(name = "player_level", nullable = false)
    private int playerLevel;

    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, orphanRemoval = true)
    List<PlayerProgressEntity> gameProgress = new ArrayList<>();


    public PlayerEntity() {}

    public PlayerEntity (String steamId, String name, int playerLevel, String avatarImgUrl){
        this.steamId = steamId;
        this.name = name;
        this.playerLevel = playerLevel;
        this.avatarImgUrl = avatarImgUrl;
    }


    public String getSteamId() { return steamId; }
    public void setSteamId(String steamId) { this.steamId = steamId; }

    public int getPlayerLevel() {return playerLevel;}
    public void setPlayerLevel(int level) {this.playerLevel = level;}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAvaterImgUrl() { return avatarImgUrl; }
    public void setAvaterImgUrl(String avaterImgUrl) { this.avatarImgUrl = avaterImgUrl; }

    public List<PlayerProgressEntity> getGameProgress() {return this.gameProgress;}


}
