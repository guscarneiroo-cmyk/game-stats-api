package com.example.game_stats_api.service.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.PlayerStatDto;
import com.example.game_stats_api.model.dota.PlayerSummaryDto;
import com.example.game_stats_api.service.SteamApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DotaPlayerService {

    private static final String PLAYER_SUMMARIES_PATH = "/ISteamUser/GetPlayerSummaries/v0002/";
    private static final String PLAYER_STATS_PATH     = "/ISteamUserStats/GetUserStatsForGame/v0002/";

    @Value("${steam.api.dota2.app-id}")
    private String dota2AppId;

    private final SteamApiService steamApiService;
    private final ObjectMapper objectMapper;

    public DotaPlayerService(SteamApiService steamApiService, ObjectMapper objectMapper) {
        this.steamApiService = steamApiService;
        this.objectMapper = objectMapper;
    }

    /**
     * Retorna o perfil público de um jogador pelo SteamID de 64 bits.
     */
    public PlayerSummaryDto getPlayerSummary(String steamId) {
        validateSteamId(steamId);
        try {
            String json = steamApiService.get(PLAYER_SUMMARIES_PATH, Map.of("steamids", steamId));
            JsonNode root = objectMapper.readTree(json);
            JsonNode players = root.path("response").path("players");

            if (players.isEmpty()) {
                throw new SteamApiException("Jogador não encontrado para steamId: " + steamId, HttpStatus.NOT_FOUND);
            }
            return objectMapper.treeToValue(players.get(0), PlayerSummaryDto.class);
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar perfil do jogador: " + e.getMessage());
        }
    }

    /**
     * Retorna estatísticas do jogador no DOTA 2 (GetUserStatsForGame).
     */
    public List<PlayerStatDto> getPlayerStats(String steamId) {
        validateSteamId(steamId);
        try {
            String json = steamApiService.get(PLAYER_STATS_PATH, Map.of(
                    "steamid", steamId,
                    "appid", dota2AppId
            ));
            JsonNode root = objectMapper.readTree(json);
            JsonNode statsNode = root.path("playerstats").path("stats");

            if (statsNode.isMissingNode() || statsNode.isEmpty()) {
                throw new SteamApiException(
                        "Estatísticas não disponíveis para este jogador. O perfil pode ser privado.",
                        HttpStatus.NOT_FOUND);
            }

            List<PlayerStatDto> stats = new ArrayList<>();
            for (JsonNode node : statsNode) {
                stats.add(objectMapper.treeToValue(node, PlayerStatDto.class));
            }
            return stats;
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar estatísticas do jogador: " + e.getMessage());
        }
    }

    private void validateSteamId(String steamId) {
        if (steamId == null || steamId.isBlank()) {
            throw new IllegalArgumentException("steamId é obrigatório");
        }
        if (!steamId.matches("\\d{17}")) {
            throw new IllegalArgumentException("steamId inválido. Deve ser um número de 17 dígitos (SteamID64).");
        }
    }
}
