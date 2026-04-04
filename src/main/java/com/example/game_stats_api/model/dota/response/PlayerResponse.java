package com.example.game_stats_api.model.dota.response;

import lombok.Data;

@Data
public class PlayerResponse {
    private String steamId;
    private String personaName;
    private String avatarFull;
    private String profileUrl;
}