// The element is read as a text asset on iOS and Android (components/TreeMapView.tsx)
const { getDefaultConfig } = require('expo/metro-config');

const config = getDefaultConfig(__dirname);
config.resolver.assetExts.push('txt');

module.exports = config;
