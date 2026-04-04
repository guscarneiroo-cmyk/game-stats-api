package com.example.game_stats_api.service.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.response.MatchDetailsResponse;
import com.example.game_stats_api.model.dota.response.MatchHistoryBySequenceResponseDto;
import com.example.game_stats_api.model.dota.response.PlayerMatchDetailsResponse;
import com.example.game_stats_api.model.dota.steam.MatchDetailDto;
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
    private static final String MATCH_HISTORY_BY_SEQUENCE_PATH = "/IDOTA2Match_570/GetMatchHistoryBySequenceNum/V001/";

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

    public List<MatchDetailDto> getMatchHistoryBySequenceNum(Long startAtMatchSeqNum, Integer matchesRequested) {
        try {
            Map<String, String> params = new HashMap<>();

            if (startAtMatchSeqNum != null) {
                params.put("start_at_match_seq_num", String.valueOf(startAtMatchSeqNum));
            }

            if (matchesRequested != null) {
                params.put("matches_requested", String.valueOf(matchesRequested));
            }

            String responseNode = steamApiService.get(MATCH_HISTORY_BY_SEQUENCE_PATH, params);

            MatchHistoryBySequenceResponseDto response =
                    objectMapper.readValue(responseNode, MatchHistoryBySequenceResponseDto.class);

            if (response == null || response.getResult() == null) {
                throw new SteamApiException("Resposta inválida ao buscar partidas por sequence number.");
            }

            if (response.getResult().getStatus() == null || response.getResult().getStatus() != 1) {
                throw new SteamApiException(
                        "Erro ao buscar partidas por sequence number: " + response.getResult().getStatusDetail()
                );
            }

            return response.getResult().getMatches() != null
                    ? response.getResult().getMatches()
                    : List.of();

        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao chamar GetMatchHistoryBySequenceNum.", e);
        }
    }

    public MatchDetailDto getMatchDetailsBySequence(Long matchSeqNum, Long expectedMatchId) {
        if (matchSeqNum == null) {
            throw new SteamApiException("matchSeqNum é obrigatório.");
        }

        List<MatchDetailDto> matches = getMatchHistoryBySequenceNum(matchSeqNum, 1);

        if (matches == null || matches.isEmpty()) {
            throw new SteamApiException("Nenhuma partida encontrada para matchSeqNum: " + matchSeqNum);
        }

        MatchDetailDto detail = matches.get(0);

        if (expectedMatchId != null
                && detail.getMatchId() != null
                && !detail.getMatchId().equals(expectedMatchId)) {
            throw new SteamApiException(
                    "Partida retornada não corresponde ao matchId esperado. Esperado: "
                            + expectedMatchId + ", retornado: " + detail.getMatchId()
            );
        }

        return detail;
    }

    public MatchDetailsResponse buildMatchDetailsResponse(Long matchId, Long matchSeqNum, Long accountId) {
        MatchDetailDto detail = getMatchDetailsBySequence(matchSeqNum, matchId);

        if (detail.getPlayers() == null || detail.getPlayers().isEmpty()) {
            throw new SteamApiException("A partida não possui jogadores.");
        }

        MatchDetailDto.MatchPlayerDto player = detail.getPlayers()
                .stream()
                .filter(p -> p.getAccountId() != null && p.getAccountId().equals(accountId))
                .findFirst()
                .orElse(null);

        if (player == null) {
            throw new SteamApiException("Jogador não encontrado na partida.");
        }

        boolean isRadiant = player.getPlayerSlot() != null && player.getPlayerSlot() < 128;
        boolean radiantWin = Boolean.TRUE.equals(detail.getRadiantWin());
        boolean win = (isRadiant && radiantWin) || (!isRadiant && !radiantWin);

        PlayerMatchDetailsResponse playerResponse = new PlayerMatchDetailsResponse();
        playerResponse.setAccountId(player.getAccountId());
        playerResponse.setHeroId(player.getHeroId());
        playerResponse.setPlayerSlot(player.getPlayerSlot());

        playerResponse.setKills(player.getKills());
        playerResponse.setDeaths(player.getDeaths());
        playerResponse.setAssists(player.getAssists());

        playerResponse.setLastHits(player.getLastHits());
        playerResponse.setDenies(player.getDenies());
        playerResponse.setGoldPerMin(player.getGoldPerMin());
        playerResponse.setXpPerMin(player.getXpPerMin());

        playerResponse.setHeroDamage(player.getHeroDamage());
        playerResponse.setTowerDamage(player.getTowerDamage());
        playerResponse.setHeroHealing(player.getHeroHealing());

        playerResponse.setItem0(player.getItem0());
        playerResponse.setItem1(player.getItem1());
        playerResponse.setItem2(player.getItem2());
        playerResponse.setItem3(player.getItem3());
        playerResponse.setItem4(player.getItem4());
        playerResponse.setItem5(player.getItem5());

        playerResponse.setWin(win);

        MatchDetailsResponse response = new MatchDetailsResponse();
        response.setMatchId(detail.getMatchId());
        response.setMatchSeqNum(detail.getMatchSeqNum());
        response.setStartTime(detail.getStartTime());
        response.setDuration(detail.getDuration());
        response.setLobbyType(detail.getLobbyType());
        response.setGameMode(detail.getGameMode());

        response.setRadiantWin(detail.getRadiantWin());
        response.setRadiantScore(detail.getRadiantScore());
        response.setDireScore(detail.getDireScore());

        response.setPlayer(playerResponse);

        return response;
    }

//    public MatchDetailDto getMatchDetails(Long matchId) {
//        if (matchId == null) {
//            throw new IllegalArgumentException("matchId é obrigatório");
//        }
//
//        try {
//            String json = steamApiService.get(MATCH_HISTORY_BY_SEQUENCE_PATH, Map.of("match_id", String.valueOf(matchId)));
//            JsonNode root = objectMapper.readTree(json);
//            JsonNode resultNode = root.path("result");
//            return objectMapper.treeToValue(resultNode, MatchDetailDto.class);
//        } catch (SteamApiException e) {
//            throw e;
//        } catch (Exception e) {
//            throw new SteamApiException("Erro ao processar detalhes da partida " + matchId + ": " + e.getMessage());
//        }
//    }


}
