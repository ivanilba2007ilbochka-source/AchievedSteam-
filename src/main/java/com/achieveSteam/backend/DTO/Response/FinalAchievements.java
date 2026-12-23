package com.achieveSteam.backend.DTO.Response;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties (ignoreUnknown = true)
public record FinalAchievements(String apiname,
                                String name,
                                String description,
                                boolean achieved,
                                String iconUrl,
                                Double percent) { }
