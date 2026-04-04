package com.example.game_stats_api.controller.dota;

import com.example.game_stats_api.model.dota.response.MatchDetailsResponse;
import com.example.game_stats_api.model.dota.response.PlayerMatchesResponse;
import com.example.game_stats_api.model.dota.response.PlayerResponse;
import com.example.game_stats_api.service.dota.DotaMatchService;
import com.example.game_stats_api.service.dota.DotaPlayerService;
import com.example.game_stats_api.utils.SteamIdUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/dota/players")
@Tag(name = "DOTA 2 — Jogadores", description = "Endpoints para consultar jogadores do DOTA 2")
public class DotaPlayerController {

    private final DotaPlayerService dotaPlayerService;
    private final DotaMatchService dotaMatchService;

    public DotaPlayerController(DotaPlayerService dotaPlayerService, DotaMatchService dotaMatchService) {
        this.dotaPlayerService = dotaPlayerService;
        this.dotaMatchService = dotaMatchService;
    }

    @GetMapping("/{steamId}")
    @Operation(
            summary = "Perfil público do jogador",
            description = """
                Retorna informações do perfil público Steam do jogador:
                nome, avatar, país, status online e URL do perfil.
                Use o SteamID de 64 bits (17 dígitos), encontrado na URL do perfil Steam.
                """
    )
    public ResponseEntity<PlayerResponse> getPlayerSummary(
            @Parameter(description = "SteamID de 64 bits do jogador (17 dígitos, ex: 76561198006918698)", required = true)
            @PathVariable String steamId) {
        log.info("Recebida requisicao playerSummary. steamId={}", steamId);
        return ResponseEntity.ok(dotaPlayerService.getPlayerResponse(steamId));
    }

    @GetMapping("/{steamId}/matches")
    @Operation(
            summary = "Histórico recente de partidas do jogador",
            description = """
                Retorna os dados básicos do jogador junto com uma lista limpa do histórico recente de partidas.
                """
    )
    public ResponseEntity<PlayerMatchesResponse> getPlayerMatchHistory(
            @Parameter(description = "SteamID de 64 bits do jogador (17 dígitos, ex: 76561198006918698)", required = true)
            @PathVariable String steamId) {
        log.info("Recebida requisicao matchHistory. steamId={}", steamId);
        return ResponseEntity.ok(dotaPlayerService.getPlayerWithMatches(steamId));
    }

    @GetMapping("/matches/{matchId}")
    @Operation(summary = "Busca detalhes de uma partida do jogador")
    public ResponseEntity<MatchDetailsResponse> getMatchDetails(
            @PathVariable Long matchId,
            @RequestParam Long matchSeqNum,
            @RequestParam String steamId
    ) {
        log.info("Recebida requisicao matchDetails. matchId={}, matchSeqNum={}, steamId={}",
                matchId, matchSeqNum, steamId);

        long accountId = SteamIdUtils.toAccountId(steamId);

        MatchDetailsResponse response =
                dotaMatchService.buildMatchDetailsResponse(matchId, matchSeqNum, accountId);

        return ResponseEntity.ok(response);
    }

}
