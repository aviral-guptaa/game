package com.game.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "quiz")
public record AppProperties(Media media, Timers timers) {

    public record Media(String storagePath) {
    }

    public record Timers(long tickMs) {
    }
}
