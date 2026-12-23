package com.achieveSteam.backend.Entities.Repos;

import com.achieveSteam.backend.Entities.PlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<PlayerEntity, String>{
    Optional<PlayerEntity> findBySteamId(String steamId);
    List<PlayerEntity> findAllBySteamIdIn(Collection<String> steamIds);
}
