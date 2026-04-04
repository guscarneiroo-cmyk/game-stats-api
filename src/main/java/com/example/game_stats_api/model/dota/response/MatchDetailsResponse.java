package com.example.game_stats_api.model.dota.response;

import lombok.Data;

@Data
public class MatchDetailsResponse {

    private Long matchId;
    private Long matchSeqNum;
    private Long startTime;
    private Integer duration;
    private Integer lobbyType;
    private Integer gameMode;

    private Boolean radiantWin;
    private Integer radiantScore;
    private Integer direScore;

    private PlayerMatchDetailsResponse player;
}