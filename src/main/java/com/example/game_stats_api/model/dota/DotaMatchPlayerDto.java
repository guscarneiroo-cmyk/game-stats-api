package com.example.game_stats_api.model.dota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DotaMatchPlayerDto {

    @JsonProperty("account_id")
    private String accountId;

    @JsonProperty("player_slot")
    private Integer playerSlot;

    @JsonProperty("team_number")
    private Integer teamNumber;

    @JsonProperty("team_slot")
    private Integer teamSlot;

    @JsonProperty("hero_id")
    private Integer heroId;

    @JsonProperty("hero_variant")
    private Integer heroVariant;
}