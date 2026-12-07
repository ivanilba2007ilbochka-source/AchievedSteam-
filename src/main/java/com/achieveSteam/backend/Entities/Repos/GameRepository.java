package com.achieveSteam.backend.Entities.Repos;

import com.achieveSteam.backend.Entities.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<GameEntity, Long> {
    Optional<GameEntity> findByAppId(Integer appId);
}
