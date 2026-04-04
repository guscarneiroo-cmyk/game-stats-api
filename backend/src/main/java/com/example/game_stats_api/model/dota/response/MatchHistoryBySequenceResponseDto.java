package com.example.game_stats_api.model.dota.response;

import com.example.game_stats_api.model.dota.steam.MatchDetailDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchHistoryBySequenceResponseDto {

    private Result result;

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Result {
        private Integer status;
        private String statusDetail;
        private List<MatchDetailDto> matches;

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getStatusDetail() {
            return statusDetail;
        }

        public void setStatusDetail(String statusDetail) {
            this.statusDetail = statusDetail;
        }

        public List<MatchDetailDto> getMatches() {
            return matches;
        }

        public void setMatches(List<MatchDetailDto> matches) {
            this.matches = matches;
        }
    }
}