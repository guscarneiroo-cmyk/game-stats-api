import {
  Image,
  Linking,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import { theme } from '../styles/theme';

//Mostra o jogador encontrado na busca e permite favoritar.

export default function PlayerCard({ player, onTrack, isTracked, onPress }) {
  if (!player) {
    return null;
  }

  async function handleOpenProfile() {
    if (!player.profileUrl) {
      return;
    }

    const supported = await Linking.canOpenURL(player.profileUrl);

    if (supported) {
      await Linking.openURL(player.profileUrl);
    }
  }

  return (
    <TouchableOpacity
      activeOpacity={0.9}
      onPress={onPress}
      disabled={!onPress}
      style={styles.card}
    >
      <Image source={{ uri: player.avatarFull }} style={styles.avatar} />

      <Text style={styles.name}>{player.personaName}</Text>
      <Text style={styles.steamId}>Steam ID: {player.steamId}</Text>

      {!!player.profileUrl && (
        <TouchableOpacity onPress={handleOpenProfile}>
          <Text style={styles.link}>Abrir perfil Steam</Text>
        </TouchableOpacity>
      )}

      <TouchableOpacity
        style={[styles.button, isTracked && styles.buttonDisabled]}
        onPress={onTrack}
        disabled={isTracked}
      >
        <Text style={styles.buttonText}>
          {isTracked ? 'Já trackeado' : 'Favoritar'}
        </Text>
      </TouchableOpacity>
    </TouchableOpacity>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: theme.colors.card,
    borderRadius: theme.radius.lg,
    padding: theme.spacing.md,
    borderWidth: 1,
    borderColor: theme.colors.border,
    marginBottom: theme.spacing.md,
  },
  avatar: {
    width: 80,
    height: 80,
    borderRadius: 12,
    marginBottom: theme.spacing.md,
    alignSelf: 'center',
  },
  name: {
    color: theme.colors.text,
    fontSize: 20,
    fontWeight: '700',
    textAlign: 'center',
    marginBottom: theme.spacing.xs,
  },
  steamId: {
    color: theme.colors.textSecondary,
    fontSize: 14,
    textAlign: 'center',
    marginBottom: theme.spacing.sm,
  },
  link: {
    color: theme.colors.primary,
    textAlign: 'center',
    marginBottom: theme.spacing.md,
    fontWeight: '600',
  },
  button: {
    backgroundColor: theme.colors.primary,
    paddingVertical: 12,
    borderRadius: theme.radius.md,
    alignItems: 'center',
  },
  buttonDisabled: {
    opacity: 0.6,
  },
  buttonText: {
    color: theme.colors.white,
    fontWeight: '700',
    fontSize: 16,
  },
});