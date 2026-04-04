package com.example.game_stats_api.utils;

import com.example.game_stats_api.model.dota.DotaMatchPlayerDto;
import com.example.game_stats_api.model.dota.steam.PlayerSummaryDto;
import com.example.game_stats_api.model.dota.response.PlayerMatchesResponse;
import com.example.game_stats_api.model.dota.response.PlayerResponse;
import com.example.game_stats_api.model.dota.response.RecentMatchResponse;
import com.example.game_stats_api.model.dota.steam.DotaMatchDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DotaMapper {

    public static PlayerResponse toPlayerResponse(PlayerSummaryDto dto) {
        PlayerResponse response = new PlayerResponse();
        response.setSteamId(dto.getSteamId());
        response.setPersonaName(dto.getPersonaName());
        response.setAvatarFull(dto.getAvatarFull());
        response.setProfileUrl(dto.getProfileUrl());
        return response;
    }

    public static RecentMatchResponse toRecentMatchResponse(DotaMatchDto dto, String accountId) {
        RecentMatchResponse response = new RecentMatchResponse();
        response.setMatchId(dto.getMatchId());
        response.setStartTime(dto.getStartTime());
        response.setLobbyType(dto.getLobbyType());

        Optional<DotaMatchPlayerDto> playerOpt = dto.getPlayers() == null
                ? Optional.empty()
                : dto.getPlayers().stream()
                .filter(player -> accountId.equals(player.getAccountId()))
                .findFirst();

        playerOpt.ifPresent(player -> {
            response.setHeroId(player.getHeroId());
            response.setAccountId(player.getAccountId());
        });

        return response;
    }

    public static List<RecentMatchResponse> toRecentMatchResponseList(List<DotaMatchDto> matches, String accountId) {
        List<RecentMatchResponse> responseList = new ArrayList<>();

        if (matches == null) {
            return responseList;
        }

        for (DotaMatchDto match : matches) {
            responseList.add(toRecentMatchResponse(match, accountId));
        }

        return responseList;
    }

    public static PlayerMatchesResponse toPlayerMatchesResponse(
            PlayerSummaryDto playerDto,
            List<DotaMatchDto> matches,
            String accountId
    ) {
        PlayerMatchesResponse response = new PlayerMatchesResponse();
        response.setPlayer(toPlayerResponse(playerDto));
        response.setMatches(toRecentMatchResponseList(matches, accountId));
        return response;
    }
}