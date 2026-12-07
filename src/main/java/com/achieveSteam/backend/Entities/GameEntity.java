package com.achieveSteam.backend.Entities;


import jakarta.persistence.*;

@Entity
@Table(name = "games")
public class GameEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_id", nullable = false)
    private Integer appId;
    private String name;

    @Column(name = "img_icon_url")
    private String imgIconUrl;

    public GameEntity() {}

    public GameEntity(Integer appId, String name, String imgIconUrl){
        this.appId = appId;
        this.name = name;
        this.imgIconUrl = imgIconUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getAppId() { return appId; }
    public void setAppId(Integer appId) { this.appId = appId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImgIconUrl() { return imgIconUrl; }
    public void setImgIconUrl(String imgIconUrl) { this.imgIconUrl = imgIconUrl; }
}
