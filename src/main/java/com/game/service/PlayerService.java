package com.game.service;

import com.game.domain.Game;
import com.game.domain.Player;
import com.game.dto.JoinGameRequest;
import com.game.dto.JoinGameResponse;
import com.game.dto.PlayerStatusDto;
import com.game.dto.RejoinRequest;
import com.game.exception.ApiException;
import com.game.repository.GameRepository;
import com.game.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PlayerService {

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final DtoMapper dtoMapper;
    private final GameStateService gameStateService;

    public PlayerService(GameRepository gameRepository,
                         PlayerRepository playerRepository,
                         DtoMapper dtoMapper,
                         GameStateService gameStateService) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.dtoMapper = dtoMapper;
        this.gameStateService = gameStateService;
    }

    @Transactional
    public JoinGameResponse joinGame(JoinGameRequest request) {
        Game game = gameRepository.findByJoinCode(request.joinCode().trim().toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Invalid join code"));
        if (playerRepository.countByGame_Id(game.getId()) >= game.getPlayerLimit()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Player limit reached");
        }
        playerRepository.findByGame_IdAndDisplayNameIgnoreCase(game.getId(), request.displayName().trim())
                .ifPresent(existing -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Display name already used");
                });
        Player player = new Player();
        player.setGame(game);
        player.setDisplayName(request.displayName().trim());
        player.setScore(0L);
        player.setActive(true);
        player.setRejoinToken(UUID.randomUUID().toString());
        player.setLastSeenAt(Instant.now());
        Player saved = playerRepository.save(player);
        return new JoinGameResponse(
                saved.getId(),
                saved.getRejoinToken(),
                dtoMapper.toGameSummary(game),
                gameStateService.toDto(game.getId(), playerRepository.countByGame_Id(game.getId()))
        );
    }

    @Transactional
    public JoinGameResponse rejoin(RejoinRequest request) {
        Player player = playerRepository.findByRejoinToken(request.rejoinToken())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Invalid rejoin token"));
        player.setLastSeenAt(Instant.now());
        playerRepository.save(player);
        return new JoinGameResponse(
                player.getId(),
                player.getRejoinToken(),
                dtoMapper.toGameSummary(player.getGame()),
                gameStateService.toDto(player.getGame().getId(), playerRepository.countByGame_Id(player.getGame().getId()))
        );
    }

    @Transactional(readOnly = true)
    public PlayerStatusDto status(Long gameId, Long playerId) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Player not found"));
        if (!player.getGame().getId().equals(gameId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Player does not belong to this game");
        }
        return dtoMapper.toPlayerStatus(player);
    }
}
