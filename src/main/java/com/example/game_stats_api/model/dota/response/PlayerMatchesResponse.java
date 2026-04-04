package com.example.game_stats_api.model.dota.response;

import lombok.Data;

import java.util.List;

@Data
public class PlayerMatchesResponse {
    private PlayerResponse player;
    private List<RecentMatchResponse> matches;
}