package com.example.game_stats_api.model.dota.response;

import lombok.Data;

@Data
public class RecentMatchResponse {
    private Long matchSeqNum;
    private Long matchId;
    private Long startTime;
    private Integer lobbyType;
    private Integer gameMode;
    private Integer heroId;
    private String accountId;
    private Integer duration;
    private Integer kills;
    private Integer deaths;
    private Integer assists;
    private Boolean win;
}