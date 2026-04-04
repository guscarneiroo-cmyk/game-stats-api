package com.example.game_stats_api.model.dota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchSummaryDto {

    @JsonProperty("match_id")
    private Long matchId;

    @JsonProperty("match_seq_num")
    private Long matchSeqNum;

    @JsonProperty("hero_id")
    private Integer heroId;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("duration")
    private Integer duration;

    @JsonProperty("player_slot")
    private Integer playerSlot;

    @JsonProperty("radiant_win")
    private Boolean radiantWin;

    @JsonProperty("kills")
    private Integer kills;

    @JsonProperty("deaths")
    private Integer deaths;

    @JsonProperty("assists")
    private Integer assists;

    @JsonProperty("skill")
    private Integer skill;

    @JsonProperty("lobby_type")
    private Integer lobbyType;

    @JsonProperty("game_mode")
    private Integer gameMode;
}