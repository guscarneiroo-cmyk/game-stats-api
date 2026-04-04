import React, { useEffect, useState } from 'react';
import {
  View,
  Text,
  Image,
  TouchableOpacity,
  Linking,
  ActivityIndicator,
  FlatList,
  StyleSheet,
} from 'react-native';
import { fetchPlayerMatches } from '../api/playersApi';

const HEROES_MAP = {
  7: {
    name: 'Earthshaker',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/earthshaker.png',
  },
  16: {
    name: 'Sand King',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/sand_king.png',
  },
  17: {
    name: 'Storm Spirit',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/storm_spirit.png',
  },
  19: {
    name: 'Tiny',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/tiny.png',
  },
  74: {
    name: 'Invoker',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/invoker.png',
  },
  99: {
    name: 'Bristleback',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/bristleback.png',
  },
  103: {
    name: 'Elder Titan',
    image:
      'https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/elder_titan.png',
  },
};

const LOBBY_TYPE_MAP = {
  0: 'Normal',
  7: 'Ranked',
};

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

function getHeroInfo(heroId) {
  return (
    HEROES_MAP[heroId] || {
      name: `Herói #${heroId}`,
      image: null,
    }
  );
}

function getLobbyLabel(lobbyType) {
  return LOBBY_TYPE_MAP[lobbyType] || `Lobby ${lobbyType}`;
}

function getGameModeLabel(gameMode) {
  return GAME_MODE_MAP[gameMode] || `Modo ${gameMode}`;
}

function formatMatchDate(startTime) {
  if (!startTime) {
    return 'Data desconhecida';
  }

  const date = new Date(startTime * 1000);

  return date.toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  });
}

function formatDuration(durationInSeconds) {
  if (durationInSeconds === null || durationInSeconds === undefined) {
    return '--';
  }

  const minutes = Math.floor(durationInSeconds / 60);
  const seconds = durationInSeconds % 60;

  return `${minutes}m ${String(seconds).padStart(2, '0')}s`;
}

function getKdaText(kills, deaths, assists) {
  return `${kills ?? 0}/${deaths ?? 0}/${assists ?? 0}`;
}

export default function PlayerDetailsScreen({ route, navigation }) {
  const { player } = route.params || {};

  const [matches, setMatches] = useState([]);
  const [isLoadingMatches, setIsLoadingMatches] = useState(false);
  const [matchesError, setMatchesError] = useState('');

  useEffect(() => {
    if (player?.steamId) {
      loadMatches();
    }
  }, [player?.steamId]);

  const handleOpenProfile = async () => {
    if (!player?.profileUrl) {
      return;
    }

    const supported = await Linking.canOpenURL(player.profileUrl);

    if (supported) {
      await Linking.openURL(player.profileUrl);
    }
  };

  const loadMatches = async () => {
    try {
      setIsLoadingMatches(true);
      setMatchesError('');

      const data = await fetchPlayerMatches(player.steamId);
      const matchesList = Array.isArray(data?.matches) ? data.matches : [];

      setMatches(matchesList.slice(0, 10));
    } catch (error) {
      console.log('Erro em loadMatches:', error);
      setMatchesError(error.message || 'Erro ao carregar partidas.');
    } finally {
      setIsLoadingMatches(false);
    }
  };

  const renderMatchItem = ({ item }) => {
    const hero = getHeroInfo(item.heroId);

    return (
      <TouchableOpacity
        style={styles.matchCard}
        activeOpacity={0.85}
        onPress={() => {
          navigation.navigate('MatchDetails', {
            matchId: item.matchId,
            matchSeqNum: item.matchSeqNum,
            steamId: player.steamId,
          });
        }}
      >
        {hero.image ? (
          <Image source={{ uri: hero.image }} style={styles.heroImage} />
        ) : (
          <View style={styles.heroPlaceholder}>
            <Text style={styles.heroPlaceholderText}>?</Text>
          </View>
        )}

        <View style={styles.matchInfo}>
          <View style={styles.matchTopRow}>
            <Text style={styles.heroName}>{hero.name}</Text>

            <View
              style={[
                styles.resultBadge,
                item.win ? styles.winBadge : styles.lossBadge,
              ]}
            >
              <Text style={styles.resultBadgeText}>
                {item.win ? 'WIN' : 'LOSS'}
              </Text>
            </View>
          </View>

          <Text style={styles.kdaText}>
            KDA: {getKdaText(item.kills, item.deaths, item.assists)}
          </Text>

          <Text style={styles.matchMeta}>
            {getGameModeLabel(item.gameMode)} • {getLobbyLabel(item.lobbyType)}
          </Text>

          <Text style={styles.matchMeta}>
            Duração: {formatDuration(item.duration)}
          </Text>

          <Text style={styles.matchMeta}>
            {formatMatchDate(item.startTime)}
          </Text>

          <Text style={styles.matchMeta}>
            Match ID: {item.matchId}
          </Text>
        </View>
      </TouchableOpacity>
    );
  };

  if (!player) {
    return (
      <View style={styles.centeredContainer}>
        <Text>Jogador não encontrado.</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <FlatList
        data={matches}
        keyExtractor={(item) => String(item.matchId)}
        renderItem={renderMatchItem}
        showsVerticalScrollIndicator={false}
        contentContainerStyle={styles.listContent}
        ListHeaderComponent={
          <View style={styles.headerContent}>
            <Image
              source={{ uri: player.avatarFull }}
              style={styles.avatar}
            />

            <Text style={styles.playerName}>
              {player.personaName}
            </Text>

            <Text style={styles.steamId}>
              Steam ID: {player.steamId}
            </Text>

            <TouchableOpacity
              onPress={handleOpenProfile}
              style={styles.profileButton}
            >
              <Text style={styles.profileButtonText}>
                Abrir perfil
              </Text>
            </TouchableOpacity>

            <View style={styles.sectionHeader}>
              <Text style={styles.sectionTitle}>Últimas 10 partidas</Text>
              <Text style={styles.sectionSubtitle}>
                Agora mostrando resultado, KDA, duração e modo de jogo.
              </Text>
            </View>

            {isLoadingMatches && (
              <ActivityIndicator size="large" style={styles.loader} />
            )}

            {!!matchesError && (
              <Text style={styles.errorText}>{matchesError}</Text>
            )}

            {!isLoadingMatches && !matchesError && matches.length === 0 && (
              <Text style={styles.emptyText}>
                Nenhuma partida encontrada.
              </Text>
            )}
          </View>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    paddingHorizontal: 16,
    paddingTop: 16,
    backgroundColor: '#f3f4f6',
  },
  listContent: {
    paddingBottom: 24,
  },
  centeredContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  headerContent: {
    alignItems: 'center',
    marginBottom: 20,
  },
  avatar: {
    width: 110,
    height: 110,
    borderRadius: 55,
    marginBottom: 16,
  },
  playerName: {
    fontSize: 26,
    fontWeight: 'bold',
    marginBottom: 8,
    textAlign: 'center',
  },
  steamId: {
    fontSize: 16,
    marginBottom: 20,
    textAlign: 'center',
  },
  profileButton: {
    backgroundColor: '#2563eb',
    paddingVertical: 12,
    paddingHorizontal: 22,
    borderRadius: 8,
    marginBottom: 24,
  },
  profileButtonText: {
    color: '#fff',
    fontWeight: 'bold',
    fontSize: 16,
  },
  sectionHeader: {
    width: '100%',
    marginBottom: 12,
  },
  sectionTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    marginBottom: 4,
  },
  sectionSubtitle: {
    fontSize: 13,
    color: '#6b7280',
  },
  loader: {
    marginTop: 16,
    marginBottom: 16,
  },
  errorText: {
    width: '100%',
    color: '#dc2626',
    fontSize: 14,
    marginTop: 8,
  },
  emptyText: {
    width: '100%',
    color: '#6b7280',
    fontSize: 14,
    marginTop: 8,
  },
  matchCard: {
    backgroundColor: '#111827',
    borderRadius: 12,
    padding: 12,
    marginBottom: 10,
    flexDirection: 'row',
    alignItems: 'center',
  },
  heroImage: {
    width: 72,
    height: 40,
    borderRadius: 6,
    marginRight: 12,
    backgroundColor: '#1f2937',
  },
  heroPlaceholder: {
    width: 72,
    height: 40,
    borderRadius: 6,
    marginRight: 12,
    backgroundColor: '#374151',
    justifyContent: 'center',
    alignItems: 'center',
  },
  heroPlaceholderText: {
    color: '#fff',
    fontWeight: 'bold',
  },
  matchInfo: {
    flex: 1,
  },
  matchTopRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 4,
  },
  heroName: {
    color: '#fff',
    fontSize: 18,
    fontWeight: 'bold',
    flex: 1,
    marginRight: 8,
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
    fontSize: 11,
    fontWeight: 'bold',
  },
  kdaText: {
    color: '#f9fafb',
    fontSize: 14,
    fontWeight: '600',
    marginBottom: 4,
  },
  matchMeta: {
    color: '#d1d5db',
    fontSize: 13,
    marginBottom: 2,
  },
});