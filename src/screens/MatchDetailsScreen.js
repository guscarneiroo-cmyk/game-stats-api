import React, { useEffect, useState } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ActivityIndicator,
  ScrollView,
} from 'react-native';
import { fetchMatchDetails } from '../api/playersApi';

const GAME_MODE_MAP = {
  1: 'All Pick',
  2: 'Captain’s Mode',
  3: 'Random Draft',
  4: 'Single Draft',
  5: 'All Random',
  11: 'Mid Only',
  18: 'Ability Draft',
  22: 'Ranked All Pick',
  23: 'Turbo',
};

const LOBBY_TYPE_MAP = {
  0: 'Normal',
  7: 'Ranked',
};

function getGameModeLabel(gameMode) {
  return GAME_MODE_MAP[gameMode] || `Modo ${gameMode}`;
}

function getLobbyLabel(lobbyType) {
  return LOBBY_TYPE_MAP[lobbyType] || `Lobby ${lobbyType}`;
}

function formatDuration(durationInSeconds) {
  if (durationInSeconds === null || durationInSeconds === undefined) {
    return '--';
  }

  const minutes = Math.floor(durationInSeconds / 60);
  const seconds = durationInSeconds % 60;

  return `${minutes}m ${String(seconds).padStart(2, '0')}s`;
}

function formatMatchDate(startTime) {
  if (!startTime) {
    return 'Data desconhecida';
  }

  const date = new Date(startTime * 1000);

  return (
    date.toLocaleDateString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    }) +
    ' ' +
    date.toLocaleTimeString('pt-BR', {
      hour: '2-digit',
      minute: '2-digit',
    })
  );
}

function StatBox({ label, value }) {
  return (
    <View style={styles.statBox}>
      <Text style={styles.statValue}>{value ?? '--'}</Text>
      <Text style={styles.statLabel}>{label}</Text>
    </View>
  );
}

export default function MatchDetailsScreen({ route }) {
  const { matchId, matchSeqNum, steamId } = route.params || {};

  const [matchDetails, setMatchDetails] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadMatchDetails();
  }, [matchId, matchSeqNum, steamId]);

  const loadMatchDetails = async () => {
    try {
      setIsLoading(true);
      setError('');

      const data = await fetchMatchDetails(matchId, matchSeqNum, steamId);
      setMatchDetails(data);
    } catch (err) {
      console.log('Erro ao buscar detalhes da partida:', err);
      setError(err.message || 'Erro ao carregar detalhes da partida.');
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return (
      <View style={styles.centered}>
        <ActivityIndicator size="large" />
        <Text style={styles.loadingText}>Carregando detalhes da partida...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.centered}>
        <Text style={styles.errorText}>{error}</Text>
      </View>
    );
  }

  if (!matchDetails || !matchDetails.player) {
    return (
      <View style={styles.centered}>
        <Text style={styles.errorText}>Detalhes da partida não encontrados.</Text>
      </View>
    );
  }

  const player = matchDetails.player;

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <View style={styles.headerCard}>
        <View style={styles.titleRow}>
          <Text style={styles.title}>Match #{matchDetails.matchId}</Text>

          <View
            style={[
              styles.resultBadge,
              player.win ? styles.winBadge : styles.lossBadge,
            ]}
          >
            <Text style={styles.resultBadgeText}>
              {player.win ? 'WIN' : 'LOSS'}
            </Text>
          </View>
        </View>

        <Text style={styles.metaText}>{formatMatchDate(matchDetails.startTime)}</Text>
        <Text style={styles.metaText}>
          {getGameModeLabel(matchDetails.gameMode)} • {getLobbyLabel(matchDetails.lobbyType)}
        </Text>
        <Text style={styles.metaText}>
          Duração: {formatDuration(matchDetails.duration)}
        </Text>
        <Text style={styles.metaText}>
          Placar: Radiant {matchDetails.radiantScore ?? '-'} x {matchDetails.direScore ?? '-'} Dire
        </Text>
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Desempenho</Text>
        <View style={styles.grid}>
          <StatBox label="Kills" value={player.kills} />
          <StatBox label="Deaths" value={player.deaths} />
          <StatBox label="Assists" value={player.assists} />
          <StatBox label="LH" value={player.lastHits} />
          <StatBox label="Denies" value={player.denies} />
          <StatBox label="GPM" value={player.goldPerMin} />
          <StatBox label="XPM" value={player.xpPerMin} />
          <StatBox label="Hero Dmg" value={player.heroDamage} />
          <StatBox label="Tower Dmg" value={player.towerDamage} />
          <StatBox label="Healing" value={player.heroHealing} />
        </View>
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Itens</Text>
        <View style={styles.grid}>
          <StatBox label="Item 0" value={player.item0} />
          <StatBox label="Item 1" value={player.item1} />
          <StatBox label="Item 2" value={player.item2} />
          <StatBox label="Item 3" value={player.item3} />
          <StatBox label="Item 4" value={player.item4} />
          <StatBox label="Item 5" value={player.item5} />
        </View>
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#0f172a',
  },
  content: {
    padding: 16,
    paddingBottom: 32,
  },
  centered: {
    flex: 1,
    backgroundColor: '#0f172a',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  loadingText: {
    marginTop: 12,
    color: '#cbd5e1',
  },
  errorText: {
    color: '#f8fafc',
    textAlign: 'center',
  },
  headerCard: {
    backgroundColor: '#111827',
    borderRadius: 14,
    padding: 16,
    marginBottom: 16,
  },
  titleRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  title: {
    color: '#fff',
    fontSize: 18,
    fontWeight: '700',
    flex: 1,
    marginRight: 10,
  },
  metaText: {
    color: '#cbd5e1',
    marginTop: 8,
    fontSize: 14,
  },
  resultBadge: {
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 999,
  },
  winBadge: {
    backgroundColor: '#166534',
  },
  lossBadge: {
    backgroundColor: '#991b1b',
  },
  resultBadgeText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 11,
  },
  section: {
    marginTop: 8,
  },
  sectionTitle: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '700',
    marginBottom: 10,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  statBox: {
    width: '48%',
    backgroundColor: '#111827',
    borderRadius: 12,
    paddingVertical: 14,
    paddingHorizontal: 12,
    marginBottom: 12,
  },
  statValue: {
    color: '#fff',
    fontSize: 18,
    fontWeight: '700',
  },
  statLabel: {
    color: '#94a3b8',
    fontSize: 12,
    marginTop: 4,
  },
});