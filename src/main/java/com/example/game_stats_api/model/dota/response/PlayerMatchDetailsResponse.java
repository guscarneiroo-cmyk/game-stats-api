package com.example.game_stats_api.model.dota.response;

import lombok.Data;

@Data
public class PlayerMatchDetailsResponse {

    private Long accountId;
    private Integer heroId;
    private Integer playerSlot;

    private Integer kills;
    private Integer deaths;
    private Integer assists;

    private Integer lastHits;
    private Integer denies;
    private Integer goldPerMin;
    private Integer xpPerMin;

    private Integer heroDamage;
    private Integer towerDamage;
    private Integer heroHealing;

    private Integer item0;
    private Integer item1;
    private Integer item2;
    private Integer item3;
    private Integer item4;
    private Integer item5;

    private Boolean win;
}