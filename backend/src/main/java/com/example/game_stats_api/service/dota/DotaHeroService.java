package com.example.game_stats_api.service.dota;

import com.example.game_stats_api.exception.SteamApiException;
import com.example.game_stats_api.model.dota.HeroDto;
import com.example.game_stats_api.service.SteamApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DotaHeroService {

    private static final String HEROES_PATH = "/IEconDOTA2_570/GetHeroes/v0001/";

    private final SteamApiService steamApiService;
    private final ObjectMapper objectMapper;

    public DotaHeroService(SteamApiService steamApiService, ObjectMapper objectMapper) {
        this.steamApiService = steamApiService;
        this.objectMapper = objectMapper;
    }

    public List<HeroDto> getAllHeroes() {
        try {
            String json = steamApiService.get(HEROES_PATH, Map.of("language", "pt-BR"));
            JsonNode root = objectMapper.readTree(json);
            JsonNode heroesNode = root.path("result").path("heroes");

            List<HeroDto> heroes = new ArrayList<>();
            for (JsonNode node : heroesNode) {
                heroes.add(objectMapper.treeToValue(node, HeroDto.class));
            }
            return heroes;
        } catch (SteamApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SteamApiException("Erro ao processar a lista de heróis: " + e.getMessage());
        }
    }

    public Optional<HeroDto> getHeroById(int id) {
        return getAllHeroes().stream()
                .filter(h -> h.getId() != null && h.getId() == id)
                .findFirst();
    }
}
