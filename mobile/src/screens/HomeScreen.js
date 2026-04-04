import { useEffect, useMemo, useState } from 'react';
import {
  ActivityIndicator,
  Alert,
  FlatList,
  SafeAreaView,
  StatusBar,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';
import { fetchPlayerBySteamId } from '../api/playersApi';
import PlayerCard from '../components/PlayerCard';
import TrackedPlayerItem from '../components/TrackedPlayerItem';
import { getTrackedPlayers, saveTrackedPlayers } from '../storage/TrackedPlayersStorage';
import { theme } from '../styles/theme';

//Essa é a Home inteira do app, busca jogador, mostra resultado, favorita, lista favoritos, remove favoritos, persistir localmente.

export default function HomeScreen({ navigation }) {
  const [steamId, setSteamId] = useState('');
  const [searchedPlayer, setSearchedPlayer] = useState(null);
  const [trackedPlayers, setTrackedPlayers] = useState([]);
  const [isLoadingSearch, setIsLoadingSearch] = useState(false);
  const [isLoadingTrackedPlayers, setIsLoadingTrackedPlayers] = useState(true);

  useEffect(() => {
    loadTrackedPlayers();
  }, []);

  async function loadTrackedPlayers() {
    try {
      const savedPlayers = await getTrackedPlayers();
      setTrackedPlayers(savedPlayers);
    } catch (error) {
      Alert.alert('Erro', 'Não foi possível carregar os jogadores salvos.');
    } finally {
      setIsLoadingTrackedPlayers(false);
    }
  }

  function handleOpenPlayerDetails(player) {
    navigation.navigate('PlayerDetails', { player });
  }

  async function handleSearchPlayer() {
    try {
      setIsLoadingSearch(true);
      const player = await fetchPlayerBySteamId(steamId);
      setSearchedPlayer(player);
    } catch (error) {
      setSearchedPlayer(null);
      Alert.alert('Erro na busca', error.message || 'Falha ao buscar jogador.');
    } finally {
      setIsLoadingSearch(false);
    }
  }

  const searchedPlayerIsTracked = useMemo(() => {
    if (!searchedPlayer) {
      return false;
    }

    return trackedPlayers.some((player) => player.steamId === searchedPlayer.steamId);
  }, [searchedPlayer, trackedPlayers]);

  async function handleTrackPlayer() {
    if (!searchedPlayer) {
      return;
    }

    const alreadyTracked = trackedPlayers.some(
      (player) => player.steamId === searchedPlayer.steamId
    );

    if (alreadyTracked) {
      Alert.alert('Aviso', 'Esse jogador já está na lista.');
      return;
    }

    const updatedPlayers = [searchedPlayer, ...trackedPlayers];

    try {
      await saveTrackedPlayers(updatedPlayers);
      setTrackedPlayers(updatedPlayers);
      Alert.alert('Sucesso', 'Jogador trackeado com sucesso.');
    } catch (error) {
      Alert.alert('Erro', 'Não foi possível salvar o jogador.');
    }
  }

  async function handleRemoveTrackedPlayer(playerSteamId) {
    const updatedPlayers = trackedPlayers.filter(
      (player) => player.steamId !== playerSteamId
    );

    try {
      await saveTrackedPlayers(updatedPlayers);
      setTrackedPlayers(updatedPlayers);
    } catch (error) {
      Alert.alert('Erro', 'Não foi possível remover o jogador.');
    }
  }

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar barStyle="light-content" />
      <View style={styles.container}>
        <Text style={styles.title}>DOTA Stats Mobile</Text>
        <Text style={styles.subtitle}>Busque e acompanhe jogadores por Steam ID</Text>

        <View style={styles.searchContainer}>
          <TextInput
            style={styles.input}
            placeholder="Digite o Steam ID"
            placeholderTextColor={theme.colors.textSecondary}
            value={steamId}
            onChangeText={setSteamId}
            autoCapitalize="none"
            autoCorrect={false}
          />

          <TouchableOpacity style={styles.searchButton} onPress={handleSearchPlayer}>
            <Text style={styles.searchButtonText}>Buscar</Text>
          </TouchableOpacity>
        </View>

        {isLoadingSearch && (
          <ActivityIndicator
            size="large"
            color={theme.colors.primary}
            style={styles.searchLoader}
          />
        )}

        {!isLoadingSearch && searchedPlayer && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Resultado da busca</Text>

            <PlayerCard
              player={searchedPlayer}
              onPress={() => handleOpenPlayerDetails(searchedPlayer)}
              onTrack={handleTrackPlayer}
              isTracked={searchedPlayerIsTracked}
            />
          </View>
        )}

        <View style={styles.listSection}>
          <Text style={styles.sectionTitle}>Jogadores trackeados</Text>

          {isLoadingTrackedPlayers ? (
            <ActivityIndicator size="small" color={theme.colors.primary} />
          ) : trackedPlayers.length === 0 ? (
            <Text style={styles.emptyText}>Nenhum jogador trackeado ainda.</Text>
          ) : (
            <FlatList
              data={trackedPlayers}
              keyExtractor={(item) => item.steamId}
              renderItem={({ item }) => (
                <TrackedPlayerItem
                  player={item}
                  onRemove={handleRemoveTrackedPlayer}
                />
              )}
              showsVerticalScrollIndicator={false}
              contentContainerStyle={styles.listContent}
            />
          )}
        </View>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: theme.colors.background,
  },
  container: {
    flex: 1,
    backgroundColor: theme.colors.background,
    paddingHorizontal: theme.spacing.md,
    paddingTop: theme.spacing.lg,
  },
  title: {
    color: theme.colors.text,
    fontSize: 28,
    fontWeight: '800',
    marginBottom: theme.spacing.xs,
  },
  subtitle: {
    color: theme.colors.textSecondary,
    fontSize: 14,
    marginBottom: theme.spacing.lg,
  },
  searchContainer: {
    marginBottom: theme.spacing.md,
  },
  input: {
    backgroundColor: theme.colors.input,
    color: theme.colors.text,
    borderWidth: 1,
    borderColor: theme.colors.border,
    borderRadius: theme.radius.md,
    paddingHorizontal: theme.spacing.md,
    paddingVertical: 14,
    marginBottom: theme.spacing.sm,
  },
  searchButton: {
    backgroundColor: theme.colors.primary,
    borderRadius: theme.radius.md,
    paddingVertical: 14,
    alignItems: 'center',
  },
  searchButtonText: {
    color: theme.colors.white,
    fontWeight: '800',
    fontSize: 16,
  },
  searchLoader: {
    marginBottom: theme.spacing.md,
  },
  section: {
    marginBottom: theme.spacing.md,
  },
  listSection: {
    flex: 1,
    marginTop: theme.spacing.sm,
  },
  sectionTitle: {
    color: theme.colors.text,
    fontSize: 18,
    fontWeight: '700',
    marginBottom: theme.spacing.md,
  },
  emptyText: {
    color: theme.colors.textSecondary,
    fontSize: 14,
  },
  listContent: {
    paddingBottom: 24,
  },
});