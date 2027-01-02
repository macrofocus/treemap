import {defineConfig} from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
    plugins: [react()],
    // The library of TreeMap is a single module of about 1.3 MB once minified
    build: {chunkSizeWarningLimit: 2000},
});
