package com.example.game_stats_api.controller.dota;

import com.example.game_stats_api.model.dota.PlayerStatDto;
import com.example.game_stats_api.model.dota.PlayerSummaryDto;
import com.example.game_stats_api.service.dota.DotaPlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dota/players")
@Tag(name = "DOTA 2 — Jogadores", description = "Endpoints para consultar jogadores do DOTA 2")
public class DotaPlayerController {

    private final DotaPlayerService dotaPlayerService;

    public DotaPlayerController(DotaPlayerService dotaPlayerService) {
        this.dotaPlayerService = dotaPlayerService;
    }

    @GetMapping("/{steamId}")
    @Operation(
            summary = "Perfil público do jogador",
            description = """
                    Retorna informações do perfil público Steam do jogador:
                    nome, avatar, país, status online e URL do perfil.
                    Use o SteamID de **64 bits** (17 dígitos), encontrado na URL do perfil Steam.
                    """
    )
    public ResponseEntity<PlayerSummaryDto> getPlayerSummary(
            @Parameter(description = "SteamID de 64 bits do jogador (17 dígitos, ex: 76561198006918698)", required = true)
            @PathVariable String steamId) {
        return ResponseEntity.ok(dotaPlayerService.getPlayerSummary(steamId));
    }

    @GetMapping("/{steamId}/stats")
    @Operation(
            summary = "Estatísticas do jogador no DOTA 2",
            description = """
                    Retorna estatísticas acumuladas do jogador no DOTA 2 (partidas jogadas, vitórias, kills, etc.).
                    **Requer que o perfil Steam seja público.**
                    Use o SteamID de **64 bits** (17 dígitos).
                    """
    )
    public ResponseEntity<List<PlayerStatDto>> getPlayerStats(
            @Parameter(description = "SteamID de 64 bits do jogador (17 dígitos, ex: 76561198006918698)", required = true)
            @PathVariable String steamId) {
        return ResponseEntity.ok(dotaPlayerService.getPlayerStats(steamId));
    }
}
