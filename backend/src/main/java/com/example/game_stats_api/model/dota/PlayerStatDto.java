package com.example.game_stats_api.model.dota;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PlayerStatDto {

    @JsonProperty("name")
    private String name;

    @JsonProperty("value")
    private Double value;
}
