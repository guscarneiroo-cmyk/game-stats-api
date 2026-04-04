import AsyncStorage from '@react-native-async-storage/async-storage';

//Salva e armazena os jogadores favoritados.

const TRACKED_PLAYERS_KEY = '@dota_stats_mobile:tracked_players';

export async function getTrackedPlayers() {
  try {
    const storedValue = await AsyncStorage.getItem(TRACKED_PLAYERS_KEY);

    if (!storedValue) {
      return [];
    }

    return JSON.parse(storedValue);
  } catch (error) {
    console.error('Erro ao carregar jogadores trackeados:', error);
    return [];
  }
}

export async function saveTrackedPlayers(players) {
  try {
    await AsyncStorage.setItem(TRACKED_PLAYERS_KEY, JSON.stringify(players));
  } catch (error) {
    console.error('Erro ao salvar jogadores trackeados:', error);
    throw error;
  }
}