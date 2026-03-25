package com.example.game_stats_api.controller.dota;

import com.example.game_stats_api.model.dota.MatchDetailDto;
import com.example.game_stats_api.model.dota.MatchSummaryDto;
import com.example.game_stats_api.service.dota.DotaMatchService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dota/matches")
@Tag(name = "DOTA 2 — Partidas", description = "Endpoints para consultar partidas do DOTA 2")
public class DotaMatchController {

    private final DotaMatchService dotaMatchService;

    public DotaMatchController(DotaMatchService dotaMatchService) {
        this.dotaMatchService = dotaMatchService;
    }

    @GetMapping
    @Operation(
            summary = "Histórico de partidas",
            description = """
                    Retorna o histórico de partidas recentes. Pode filtrar por jogador (`accountId`),
                    herói (`heroId`) e limitar a quantidade de resultados (`count`, máximo 100).
                    O `accountId` é o SteamID de **32 bits** do jogador (não o de 64 bits da URL do perfil).
                    """
    )
    public ResponseEntity<List<MatchSummaryDto>> getMatchHistory(
            @Parameter(description = "ID da conta Steam de 32 bits do jogador (opcional)")
            @RequestParam(required = false) Long accountId,
            @Parameter(description = "Filtra por ID do herói (opcional)")
            @RequestParam(required = false) Integer heroId,
            @Parameter(description = "Quantidade de partidas por página (1-100, padrão: 25)")
            @RequestParam(required = false, defaultValue = "25") Integer count) {
        return ResponseEntity.ok(dotaMatchService.getMatchHistory(accountId, heroId, count));
    }

    @GetMapping("/live")
    @Operation(
            summary = "Partidas profissionais ao vivo",
            description = "Retorna as partidas de ligas profissionais acontecendo ao vivo neste momento."
    )
    public ResponseEntity<JsonNode> getLiveLeagueGames() {
        return ResponseEntity.ok(dotaMatchService.getLiveLeagueGames());
    }

    @GetMapping("/{matchId}")
    @Operation(
            summary = "Detalhes de uma partida",
            description = "Retorna os detalhes completos de uma partida incluindo todos os 10 jogadores, itens, KDA, GPM e XPM."
    )
    public ResponseEntity<MatchDetailDto> getMatchDetails(
            @Parameter(description = "ID único da partida (ex: 8136456789)", required = true)
            @PathVariable Long matchId) {
        return ResponseEntity.ok(dotaMatchService.getMatchDetails(matchId));
    }
}
