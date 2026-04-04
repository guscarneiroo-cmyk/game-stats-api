package com.example.game_stats_api.utils;

public final class SteamIdUtils {

    private static final long STEAM_ID_OFFSET = 76561197960265728L;

    private SteamIdUtils() {
    }

    public static long toAccountId(String steamId) {
        return Long.parseLong(steamId.trim()) - STEAM_ID_OFFSET;
    }

    public static String accountIdToSteamId(String accountId) {

        long accId = Long.parseLong(accountId.trim());
        long steamId = accId + STEAM_ID_OFFSET;
        return String.valueOf(steamId);
    }
}