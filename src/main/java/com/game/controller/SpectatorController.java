package com.game.controller;

import com.game.dto.SpectatorViewDto;
import com.game.service.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class SpectatorController {

    private final GameService gameService;

    public SpectatorController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/{gameId}/spectator")
    public SpectatorViewDto spectatorView(@PathVariable Long gameId) {
        return gameService.spectatorView(gameId);
    }
}
