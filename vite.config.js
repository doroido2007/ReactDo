import path from 'node:path'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { createApi } from './server/api.js'

// 画面と同じサーバーで、データベースとやりとりするAPI（/api/...）も動かす
function todoApi() {
  const start = (server) => {
    server.middlewares.use('/api', createApi(path.join(server.config.root, 'data', 'todo.db')));
  };
  return { name: 'todo-api', configureServer: start, configurePreviewServer: start };
}

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), todoApi()],
  server: { watch: { ignored: ['**/data/**', '**/todo-spring/**'] } },
})
