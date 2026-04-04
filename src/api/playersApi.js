import { API_BASE_URL } from './config';

export async function fetchPlayerBySteamId(steamId) {
  const cleanSteamId = String(steamId).trim();

  if (!cleanSteamId) {
    throw new Error('Informe um Steam ID.');
  }

  const url = `${API_BASE_URL}/api/dota/players/${cleanSteamId}`;
  console.log('Chamando URL:', url);

  try {
    const response = await fetch(url);

    if (!response.ok) {
      throw new Error(`Erro HTTP ${response.status}`);
    }

    const data = await response.json();

    return {
      steamId: data.steamId,
      personaName: data.personaName,
      avatarFull: data.avatarFull,
      profileUrl: data.profileUrl,
    };
  } catch (error) {
    console.error('Erro ao buscar jogador:', error);
    throw new Error(`Falha ao conectar com a API em ${url}`);
  }
}

export async function fetchPlayerMatches(steamId) {
  const cleanSteamId = String(steamId).trim();

  if (!cleanSteamId) {
    throw new Error('Informe um Steam ID.');
  }
  
  try {
    const response = await fetch(
      `${API_BASE_URL}/api/dota/players/${cleanSteamId}/matches`
    );

    if (!response.ok) {
      throw new Error('Erro ao buscar partidas');
    }

    const data = await response.json();

    return data;
  } catch (error) {
    throw error;
  }
}

export async function fetchMatchDetails(matchId, matchSeqNum, steamId) {
  const url =
    `${API_BASE_URL}/api/dota/players/matches/${matchId}` +
    `?matchSeqNum=${matchSeqNum}&steamId=${steamId}`;

  const response = await fetch(url);

  if (!response.ok) {
    throw new Error(`Erro HTTP ${response.status} ao buscar detalhes da partida.`);
  }

  const data = await response.json();
  return data;
}
// import { API_BASE_URL } from './config';

// export async function fetchPlayerBySteamId(steamId) {
//   const cleanSteamId = String(steamId).trim();

//   if (!cleanSteamId) {
//     throw new Error('Informe um Steam ID.');
//   }

//   const url = `${API_BASE_URL}/api/dota/players/${cleanSteamId}`;

//   console.log('Chamando URL:', url);

//   try {
//     const response = await fetch(url);

//     if (!response.ok) {
//       throw new Error(`Erro HTTP ${response.status}`);
//     }

//     const data = await response.json();

//     return {
//       steamId: data.steamId,
//       personaName: data.personaName,
//       avatarFull: data.avatarFull,
//       profileUrl: data.profileUrl,
//     };
//   } catch (error) {
//     console.error('Erro ao buscar jogador:', error);
//     throw new Error(`Falha ao conectar com a API em ${url}`);
//   }
// }