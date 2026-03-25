package com.example.game_stats_api.service.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.MatchDetailDto;
import com.example.game_stats_api.model.dota.MatchSummaryDto;
import com.example.game_stats_api.service.SteamApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DotaMatchService {

    private static final String MATCH_HISTORY_PATH  = "/IDOTA2Match_570/GetMatchHistory/V001/";
    private static final String MATCH_DETAILS_PATH  = "/IDOTA2Match_570/GetMatchDetails/v1/";
    private static final String LIVE_LEAGUE_PATH    = "/IDOTA2Match_570/GetLiveLeagueGames/v1/";

    private final SteamApiService steamApiService;
    private final ObjectMapper objectMapper;

    public DotaMatchService(SteamApiService steamApiService, ObjectMapper objectMapper) {
        this.steamApiService = steamApiService;
        this.objectMapper = objectMapper;
    }

    /**
     * Retorna histórico de partidas de um jogador.
     *
     * @param accountId ID da conta Steam (32-bit)
     * @param heroId    filtra por herói (opcional)
     * @param count     número máximo de partidas (1-100, padrão 25)
     */
    public List<MatchSummaryDto> getMatchHistory(Long accountId, Integer heroId, Integer count) {
        Map<String, String> params = new HashMap<>();

        if (accountId != null) {
            params.put("account_id", String.valueOf(accountId));
        }
        if (heroId != null) {
            params.put("hero_id", String.valueOf(heroId));
        }
        int limit = (count != null && count > 0 && count <= 100) ? count : 25;
        params.put("matches_requested", String.valueOf(limit));

        try {
            String json = steamApiService.get(MATCH_HISTORY_PATH, params);
            JsonNode root = objectMapper.readTree(json);
            JsonNode matchesNode = root.path("result").path("matches");

            List<MatchSummaryDto> matches = new ArrayList<>();
            for (JsonNode node : matchesNode) {
                matches.add(objectMapper.treeToValue(node, MatchSummaryDto.class));
            }
            return matches;
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar histórico de partidas: " + e.getMessage());
        }
    }

    public MatchDetailDto getMatchDetails(Long matchId) {
        if (matchId == null) {
            throw new IllegalArgumentException("matchId é obrigatório");
        }

        try {
            String json = steamApiService.get(MATCH_DETAILS_PATH, Map.of("match_id", String.valueOf(matchId)));
            JsonNode root = objectMapper.readTree(json);
            JsonNode resultNode = root.path("result");
            return objectMapper.treeToValue(resultNode, MatchDetailDto.class);
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar detalhes da partida " + matchId + ": " + e.getMessage());
        }
    }

    public JsonNode getLiveLeagueGames() {
        try {
            String json = steamApiService.get(LIVE_LEAGUE_PATH, null);
            JsonNode root = objectMapper.readTree(json);
            return root.path("result").path("games");
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar partidas ao vivo: " + e.getMessage());
        }
    }
}
