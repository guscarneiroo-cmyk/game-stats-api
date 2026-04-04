package com.example.game_stats_api.controller.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.HeroDto;
import com.example.game_stats_api.service.dota.DotaHeroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dota/heroes")
@Tag(name = "DOTA 2 — Heróis", description = "Endpoints para consultar heróis do DOTA 2")
public class DotaHeroController {

    private final DotaHeroService dotaHeroService;

    public DotaHeroController(DotaHeroService dotaHeroService) {
        this.dotaHeroService = dotaHeroService;
    }

    @GetMapping
    @Operation(
            summary = "Lista todos os heróis",
            description = "Retorna a lista completa de heróis do DOTA 2 com atributos, tipo de ataque e roles."
    )
    public ResponseEntity<List<HeroDto>> getAllHeroes() {
        return ResponseEntity.ok(dotaHeroService.getAllHeroes());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Busca herói por ID",
            description = "Retorna os detalhes de um herói específico pelo seu ID numérico."
    )
    public ResponseEntity<?> getHeroById(
            @Parameter(description = "ID numérico do herói (ex: 1 = Anti-Mage)", required = true)
            @PathVariable int id) {
        return dotaHeroService.getHeroById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseThrow(() -> new SteamApiException(
                        "Herói com ID " + id + " não encontrado.", HttpStatus.NOT_FOUND));
    }
}
