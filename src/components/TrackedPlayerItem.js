import { Image, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { theme } from '../styles/theme';

//Renderiza cada jogador salvo na lista principal.

export default function TrackedPlayerItem({ player, onRemove }) {
  return (
    <View style={styles.container}>
      <View style={styles.left}>
        <Image source={{ uri: player.avatarFull }} style={styles.avatar} />

        <View style={styles.textContainer}>
          <Text style={styles.name}>{player.personaName}</Text>
          <Text style={styles.steamId}>{player.steamId}</Text>
        </View>
      </View>

      <TouchableOpacity style={styles.removeButton} onPress={() => onRemove(player.steamId)}>
        <Text style={styles.removeButtonText}>Remover</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    backgroundColor: theme.colors.cardAlt,
    borderRadius: theme.radius.md,
    padding: theme.spacing.md,
    marginBottom: theme.spacing.sm,
    borderWidth: 1,
    borderColor: theme.colors.border,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  left: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
    marginRight: theme.spacing.sm,
  },
  avatar: {
    width: 52,
    height: 52,
    borderRadius: 10,
    marginRight: theme.spacing.md,
  },
  textContainer: {
    flexShrink: 1,
  },
  name: {
    color: theme.colors.text,
    fontSize: 16,
    fontWeight: '700',
  },
  steamId: {
    color: theme.colors.textSecondary,
    fontSize: 13,
    marginTop: 2,
  },
  removeButton: {
    backgroundColor: theme.colors.danger,
    borderRadius: theme.radius.md,
    paddingHorizontal: 14,
    paddingVertical: 10,
  },
  removeButtonText: {
    color: theme.colors.white,
    fontWeight: '700',
  },
});