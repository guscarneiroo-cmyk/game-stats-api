package com.example.game_stats_api.model.dota;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DotaMatchHistoryResponseDto {

    @JsonProperty("result")
    private DotaMatchHistoryResultDto result;
}