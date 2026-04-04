package com.example.game_stats_api.service.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.DotaMatchHistoryResponseDto;
import com.example.game_stats_api.model.dota.MatchSummaryDto;
import com.example.game_stats_api.model.dota.response.PlayerMatchesResponse;
import com.example.game_stats_api.model.dota.response.PlayerResponse;
import com.example.game_stats_api.model.dota.response.RecentMatchResponse;
import com.example.game_stats_api.model.dota.steam.MatchDetailDto;
import com.example.game_stats_api.model.dota.steam.PlayerSummaryDto;
import com.example.game_stats_api.service.SteamApiService;
import com.example.game_stats_api.utils.DotaMapper;
import com.example.game_stats_api.utils.SteamIdUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;



@Slf4j
@Service
public class DotaPlayerService {

    private static final String PLAYER_SUMMARIES_PATH = "/ISteamUser/GetPlayerSummaries/v2/";
//    private static final String PLAYER_STATS_PATH     = "/IDOTA2Match_570/GetMatchHistory/v1";
    private static final String MATCH_HISTORY_PATH    = "/IDOTA2Match_570/GetMatchHistory/V001";

    private final SteamApiService steamApiService;
    private final ObjectMapper objectMapper;
    private final DotaMatchService dotaMatchService;

    public DotaPlayerService(SteamApiService steamApiService, ObjectMapper objectMapper, DotaMatchService dotaMatchService) {
        this.steamApiService = steamApiService;
        this.objectMapper = objectMapper;
        this.dotaMatchService = dotaMatchService;
    }

    /**
     * Retorna o perfil público de um jogador pelo SteamID de 64 bits.
     */
    public PlayerSummaryDto getPlayerSummary(String steamId) {

        String convertedStemId = validateSteamId(steamId);
        log.info("valor do converted: convertedStemId={}", convertedStemId);

        try {
            String json = steamApiService.get(
                    PLAYER_SUMMARIES_PATH,
                    Map.of("steamids", convertedStemId)
            );

            log.info("Consultando summary do jogador. steamId={}", steamId);
            log.debug("Resposta bruta GetPlayerSummaries: {}", json);

            JsonNode root = objectMapper.readTree(json);
            JsonNode players = root.path("response").path("players");

            if (!players.isArray() || players.isEmpty()) {
                throw new SteamApiException(
                        "Jogador não encontrado para steamId: " + steamId,
                        HttpStatus.NOT_FOUND
                );
            }

            PlayerSummaryDto summary = objectMapper.treeToValue(players.get(0), PlayerSummaryDto.class);

            log.info("Summary carregado com sucesso. steamId={}", steamId);

            return summary;

        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao processar perfil do jogador. steamId={}", steamId, e);
            throw new SteamApiException("Erro ao processar perfil do jogador: " + e.getMessage());
        }
    }

    public DotaMatchHistoryResponseDto getPlayerMatchHistory(String steamId) {

        String validateSteamId = validateSteamId(steamId);
        long accountId = SteamIdUtils.toAccountId(validateSteamId);

        try {

            log.info("Consultando histórico de partidas. steamId={}", steamId);

            String json = steamApiService.get(
                    MATCH_HISTORY_PATH,
                    Map.of("account_id", String.valueOf(accountId))
            );

            log.debug("Resposta bruta GetMatchHistory: {}", json);

            DotaMatchHistoryResponseDto response =
                    objectMapper.readValue(json, DotaMatchHistoryResponseDto.class);

            if (response == null || response.getResult() == null) {
                throw new SteamApiException(
                        "Resposta inválida ao buscar histórico de partidas.",
                        HttpStatus.BAD_GATEWAY
                );
            }

            if (response.getResult().getMatches() == null) {
                throw new SteamApiException(
                        "Histórico de partidas não disponível para este jogador.",
                        HttpStatus.NOT_FOUND
                );
            }

            log.info("Histórico carregado com sucesso. steamId={}", steamId);

            return response;

        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao processar histórico de partidas. steamId={}", steamId, e);
            throw new SteamApiException("Erro ao processar histórico de partidas: " + e.getMessage());
        }
    }

    public PlayerResponse getPlayerResponse(String steamId) {
        PlayerSummaryDto summary = getPlayerSummary(steamId);
        return DotaMapper.toPlayerResponse(summary);
    }

    public PlayerMatchesResponse getPlayerWithMatches(String steamId) {

        String validatedSteamId = validateSteamId(steamId);
        long accountId = SteamIdUtils.toAccountId(validatedSteamId);

        PlayerSummaryDto playerSummary = getPlayerSummary(validatedSteamId);

        List<MatchSummaryDto> history = dotaMatchService.getMatchHistory(accountId, null, 10);

        List<RecentMatchResponse> matches = new ArrayList<>();

        for (MatchSummaryDto match : history) {
            try {
                MatchDetailDto details = dotaMatchService.getMatchDetailsBySequence(
                        match.getMatchSeqNum(),
                        match.getMatchId()
                );

                if (details == null || details.getPlayers() == null) {
                    continue;
                }

                MatchDetailDto.MatchPlayerDto player = details.getPlayers()
                        .stream()
                        .filter(p -> p.getAccountId() != null && p.getAccountId().equals(accountId))
                        .findFirst()
                        .orElse(null);

                if (player == null) {
                    continue;
                }

                boolean isRadiant = player.getPlayerSlot() != null && player.getPlayerSlot() < 128;
                boolean radiantWin = Boolean.TRUE.equals(details.getRadiantWin());
                boolean win = (isRadiant && radiantWin) || (!isRadiant && !radiantWin);

                RecentMatchResponse response = new RecentMatchResponse();

                response.setMatchSeqNum(match.getMatchSeqNum());
                response.setMatchId(details.getMatchId());
                response.setStartTime(details.getStartTime());
                response.setLobbyType(details.getLobbyType());
                response.setGameMode(details.getGameMode());

                response.setHeroId(player.getHeroId());
                response.setAccountId(String.valueOf(player.getAccountId()));

                response.setDuration(details.getDuration());

                response.setKills(player.getKills());
                response.setDeaths(player.getDeaths());
                response.setAssists(player.getAssists());

                response.setWin(win);

                matches.add(response);

            } catch (Exception e) {
                log.warn(
                        "Não foi possível enriquecer a partida. steamId={}, matchId={}, matchSeqNum={}",
                        steamId,
                        match.getMatchId(),
                        match.getMatchSeqNum(),
                        e
                );
            }
        }

        PlayerMatchesResponse result = new PlayerMatchesResponse();
        result.setPlayer(DotaMapper.toPlayerResponse(playerSummary));
        result.setMatches(matches);

        return result;
    }

    private String validateSteamId(String steamId) {
        if (steamId == null || steamId.isBlank()) {
            throw new SteamApiException("steamId é obrigatório", HttpStatus.BAD_REQUEST);
        }
        if (!steamId.matches("\\d{17}")) {
            return SteamIdUtils.accountIdToSteamId(steamId);

            //throw new SteamApiException("steamId inválido. Deve ser um número de 17 dígitos (SteamID64).", HttpStatus.BAD_REQUEST);
        }
        return steamId;
    }
}
