// TreeMap in React Native (Expo): the Web Component <macrofocus-treemap> in a web view on iOS and Android, and as itself
// on the web (components/TreeMapView.tsx and TreeMapView.web.tsx)
import { StatusBar } from 'expo-status-bar';
import { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import TreeMapView from './components/TreeMapView';

// The data: one row per company of the Forbes Global 2000 (2021)
const companies: Record<string, unknown>[] = require('./assets/Forbes Global 2000 - 2021.json').data;

const algorithms = { squarified: 'Squarified', voronoi: 'Voronoi', 'circle-packing': 'Circle packing' };

export default function App() {
  const [algorithm, setAlgorithm] = useState('squarified');
  const [selected, setSelected] = useState<string[]>([]);

  return (
    <SafeAreaProvider>
      <SafeAreaView style={styles.page}>
        <View style={styles.menu}>
          {Object.entries(algorithms).map(([value, label]) => (
            <Pressable key={value} accessibilityRole="button" onPress={() => setAlgorithm(value)}
                       style={[styles.chip, algorithm === value && styles.chosen]}>
              <Text>{label}</Text>
            </Pressable>
          ))}
        </View>
        <TreeMapView data={companies} groupBy={['Sector', 'Industry']} size="Market Value" color="Profits"
                     palette="negpos" colorRange={[-63.93, 63.93]} labels="Company" algorithm={algorithm}
                     onSelectionChange={setSelected} />
        <Text style={styles.status} testID="status">
          {selected.length === 0 ? 'Tap a company to select it' : `Selected: ${selected.join(', ')}`}
        </Text>
        <StatusBar style="auto" />
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  page: { flex: 1, backgroundColor: '#fff' },
  menu: { flexDirection: 'row', gap: 8, padding: 8 },
  chip: { paddingHorizontal: 12, paddingVertical: 6, borderRadius: 16, borderWidth: 1, borderColor: '#ccc' },
  chosen: { backgroundColor: '#dcefdc', borderColor: '#4a9a4a' },
  status: { padding: 12, fontSize: 14 },
});
