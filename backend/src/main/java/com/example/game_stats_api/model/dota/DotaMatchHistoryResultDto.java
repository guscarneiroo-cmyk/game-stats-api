package com.example.game_stats_api.model.dota;

import com.example.game_stats_api.model.dota.steam.DotaMatchDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DotaMatchHistoryResultDto {

    @JsonProperty("status")
    private Integer status;

    @JsonProperty("num_results")
    private Integer numResults;

    @JsonProperty("total_results")
    private Integer totalResults;

    @JsonProperty("results_remaining")
    private Integer resultsRemaining;

    @JsonProperty("matches")
    private List<DotaMatchDto> matches;
}