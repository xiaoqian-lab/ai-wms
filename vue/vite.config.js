import {defineConfig, loadEnv} from 'vite'
import path from 'path';
import createVitePlugins from "./src/vite/plugins/index.js";

export default defineConfig(({mode, command}) => {
    // 1. 加载环境变量
    const env = loadEnv(mode, process.cwd())
    return {
        // 基础配置
        base: '/',

        // 插件配置
        plugins: createVitePlugins(env, command === 'build'),

        // 路径解析配置
        resolve: {
            alias: {
                // '~': 指向项目根目录
                '~': path.resolve(import.meta.dirname, './'),
                '@': path.resolve(import.meta.dirname, './src')
            },

            // 自动解析的扩展名
            extensions: [
                '.mjs',
                '.js',
                '.ts',
                '.jsx',
                '.tsx',
                '.json',
                '.vue'
            ]
        },

        // 服务配置
        server: {
            port: 90,
            host: true,
            open: true,
            // 代理配置
            proxy: {
                '/api': {
                    target: env.VITE_RBAC_TARGET || 'http://localhost:8081',
                    changeOrigin: true,
                },
                '/base': {
                    target: 'http://localhost:8080',
                    changeOrigin: true,
                    rewrite: (p) => p.replace(/^\/base/, '')
                }
            }
        }
    }
})
