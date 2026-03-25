package com.example.game_stats_api.service;

import com.example.game_stats_api.exception.SteamApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class SteamApiService {

    private final RestClient steamRestClient;

    @Value("${steam.api.key}")
    private String apiKey;

    public SteamApiService(RestClient steamRestClient) {
        this.steamRestClient = steamRestClient;
    }

    /**
     * Faz uma requisição GET à Steam API retornando o body como String (JSON bruto).
     * Permite que cada serviço deserialize conforme necessário.
     */
    public String get(String path, Map<String, String> queryParams) {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath(path)
                .queryParam("key", apiKey)
                .queryParam("format", "json");

        if (queryParams != null) {
            queryParams.forEach(uriBuilder::queryParam);
        }

        String uri = uriBuilder.build().toUriString();

        try {
            return steamRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            throw new SteamApiException(
                    "Erro ao chamar a Steam API [" + path + "]: HTTP " + e.getStatusCode() + " — " + e.getMessage(), e);
        } catch (Exception e) {
            throw new SteamApiException("Falha na comunicação com a Steam API: " + e.getMessage(), e);
        }
    }
}
