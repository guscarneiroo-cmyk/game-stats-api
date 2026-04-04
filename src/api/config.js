// Define a URL base do backend conforme onde você vai rodar o app.

// Android Emulator (Android Studio):
const ANDROID_EMULATOR_URL = 'http://10.0.2.2:8080';

// Celular físico na mesma rede Wi-Fi:
const PHYSICAL_DEVICE_URL = 'http://192.168.3.93:8080';

// Escolha UMA:
//export const API_BASE_URL = ANDROID_EMULATOR_URL;

// export const API_BASE_URL = IOS_SIMULATOR_URL;
 export const API_BASE_URL = PHYSICAL_DEVICE_URL;