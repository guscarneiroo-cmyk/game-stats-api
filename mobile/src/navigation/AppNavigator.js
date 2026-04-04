import React from 'react';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import MatchDetailsScreen from '../screens/MatchDetailsScreen';

import HomeScreen from '../screens/HomeScreen';
import PlayerDetailsScreen from '../screens/PlayersDetailsScreen';

const Stack = createNativeStackNavigator();

export default function AppNavigator() {
  return (
    <NavigationContainer>
      <Stack.Navigator
        initialRouteName="Home"
        screenOptions={{
          headerTitleAlign: 'center',
        }}
      >
        <Stack.Screen
          name="Home"
          component={HomeScreen}
          options={{ title: 'DOTA Stats' }}
        />
        <Stack.Screen
          name="PlayerDetails"
          component={PlayerDetailsScreen}
          options={{ title: 'Detalhes do Jogador' }}
        />
        <Stack.Screen
          name="MatchDetails"
          component={MatchDetailsScreen}
          options={{ title: 'Detalhes da Partida' }}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
}