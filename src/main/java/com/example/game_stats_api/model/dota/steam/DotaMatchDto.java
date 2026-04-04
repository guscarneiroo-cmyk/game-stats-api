package com.example.game_stats_api.model.dota.steam;

import com.example.game_stats_api.model.dota.DotaMatchPlayerDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DotaMatchDto {

    @JsonProperty("match_id")
    private Long matchId;

    @JsonProperty("match_seq_num")
    private Long matchSeqNum;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("lobby_type")
    private Integer lobbyType;

    @JsonProperty("radiant_team_id")
    private Long radiantTeamId;

    @JsonProperty("dire_team_id")
    private Long direTeamId;

    @JsonProperty("players")
    private List<DotaMatchPlayerDto> players;
}