package com.example.game_stats_api.model.dota.steam;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchDetailDto {

    @JsonProperty("match_id")
    private Long matchId;

    @JsonProperty("radiant_win")
    private Boolean radiantWin;

    @JsonProperty("duration")
    private Integer duration;

    @JsonProperty("pre_game_duration")
    private Integer preGameDuration;

    @JsonProperty("start_time")
    private Long startTime;

    @JsonProperty("match_seq_num")
    private Long matchSeqNum;

    @JsonProperty("tower_status_radiant")
    private Integer towerStatusRadiant;

    @JsonProperty("tower_status_dire")
    private Integer towerStatusDire;

    @JsonProperty("barracks_status_radiant")
    private Integer barracksStatusRadiant;

    @JsonProperty("barracks_status_dire")
    private Integer barracksStatusDire;

    @JsonProperty("cluster")
    private Integer cluster;

    @JsonProperty("first_blood_time")
    private Integer firstBloodTime;

    @JsonProperty("lobby_type")
    private Integer lobbyType;

    @JsonProperty("human_players")
    private Integer humanPlayers;

    @JsonProperty("leagueid")
    private Integer leagueId;

    @JsonProperty("game_mode")
    private Integer gameMode;

    @JsonProperty("radiant_score")
    private Integer radiantScore;

    @JsonProperty("dire_score")
    private Integer direScore;

    @JsonProperty("players")
    private List<MatchPlayerDto> players;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchPlayerDto {

        @JsonProperty("account_id")
        private Long accountId;

        @JsonProperty("player_slot")
        private Integer playerSlot;

        @JsonProperty("team_number")
        private Integer teamNumber;

        @JsonProperty("hero_id")
        private Integer heroId;

        @JsonProperty("item_0")
        private Integer item0;

        @JsonProperty("item_1")
        private Integer item1;

        @JsonProperty("item_2")
        private Integer item2;

        @JsonProperty("item_3")
        private Integer item3;

        @JsonProperty("item_4")
        private Integer item4;

        @JsonProperty("item_5")
        private Integer item5;

        @JsonProperty("kills")
        private Integer kills;

        @JsonProperty("deaths")
        private Integer deaths;

        @JsonProperty("assists")
        private Integer assists;

        @JsonProperty("last_hits")
        private Integer lastHits;

        @JsonProperty("denies")
        private Integer denies;

        @JsonProperty("gold_per_min")
        private Integer goldPerMin;

        @JsonProperty("xp_per_min")
        private Integer xpPerMin;

        @JsonProperty("level")
        private Integer level;

        @JsonProperty("net_worth")
        private Integer netWorth;

        @JsonProperty("hero_damage")
        private Integer heroDamage;

        @JsonProperty("tower_damage")
        private Integer towerDamage;

        @JsonProperty("hero_healing")
        private Integer heroHealing;

        @JsonProperty("personaname")
        private String personaName;
    }
}
