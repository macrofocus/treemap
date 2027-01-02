import {defineConfig} from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
    plugins: [vue()],
    // The library of TreeMap is a single module of about 1.3 MB once minified
    build: {chunkSizeWarningLimit: 2000},
});
