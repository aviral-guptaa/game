package com.game.dto;

public record GameEventDto(
        String type,
        Object payload
) {
}
