package com.achieveSteam.backend.Entities.Repos;


import com.achieveSteam.backend.Entities.PlayerProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerProgressRepository extends JpaRepository<PlayerProgressEntity, Long> {

    List<PlayerProgressEntity> findByPlayerSteamId(String steamId);

    Optional<PlayerProgressEntity> findByPlayerSteamIdAndGameAppId(String steamId, Integer appId);
}