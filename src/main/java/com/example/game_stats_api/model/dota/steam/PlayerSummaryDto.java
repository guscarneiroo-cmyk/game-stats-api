package com.example.game_stats_api.model.dota.steam;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PlayerSummaryDto {

    @JsonProperty("steamid")
    private String steamId;

    @JsonProperty("communityvisibilitystate")
    private Integer communityVisibilityState;

    @JsonProperty("profilestate")
    private Integer profileState;

    @JsonProperty("personaname")
    private String personaName;

    @JsonProperty("commentpermission")
    private Integer commentPermission;

    @JsonProperty("profileurl")
    private String profileUrl;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("avatarmedium")
    private String avatarMedium;

    @JsonProperty("avatarfull")
    private String avatarFull;

    @JsonProperty("avatarhash")
    private String avatarHash;

    @JsonProperty("lastlogoff")
    private Long lastLogOff;

    @JsonProperty("personastate")
    private Integer personaState;

    @JsonProperty("realname")
    private String realName;

    @JsonProperty("primaryclanid")
    private String primaryClanId;

    @JsonProperty("timecreated")
    private Long timeCreated;

    @JsonProperty("personastateflags")
    private Integer personaStateFlags;

    @JsonProperty("loccountrycode")
    private String locCountryCode;
}
