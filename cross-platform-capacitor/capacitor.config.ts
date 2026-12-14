import type { CapacitorConfig } from '@capacitor/cli';

const isLiveServer = Boolean(process.env.CAP_SERVER_URL);

const config: CapacitorConfig = {
  appId: 'com.aistudio.bharatiyashiksha.xkqpmz',
  appName: 'Bharatiya Shiksha',
  // For static Next.js export use 'out'; for SSR Next.js (API routes + Supabase) set CAP_SERVER_URL
  webDir: 'out',
  server: isLiveServer
    ? {
        url: process.env.CAP_SERVER_URL,
        cleartext: false,
        androidScheme: 'https',
        iosScheme: 'capacitor',
      }
    : {
        androidScheme: 'https',
        iosScheme: 'capacitor',
      },
  plugins: {
    SplashScreen: {
      launchShowDuration: 1500,
      launchAutoHide: true,
      backgroundColor: '#0F172A',
      androidSplashResourceName: 'bg_splash_screen',
      showSpinner: false,
    },
    StatusBar: {
      style: 'DARK',
      backgroundColor: '#0F172A',
    },
    PushNotifications: {
      presentationOptions: ['badge', 'sound', 'alert'],
    },
    Keyboard: {
      resize: 'body',
      resizeOnFullScreen: true,
    },
  },
  ios: {
    contentInset: 'automatic',
    allowsLinkPreview: false,
  },
  android: {
    allowMixedContent: false,
    captureInput: true,
  },
};

export default config;
