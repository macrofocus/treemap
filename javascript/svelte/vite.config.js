import {defineConfig} from 'vite';
import {svelte} from '@sveltejs/vite-plugin-svelte';

export default defineConfig({
    plugins: [svelte()],
    // The library of TreeMap is a single module of about 1.3 MB once minified
    build: {chunkSizeWarningLimit: 2000},
});
