// 导入vue的插件

import vue from "@vitejs/plugin-vue";
import vueDevTools from 'vite-plugin-vue-devtools';

export default function createVitePlugins(viteEnv, isBuild = false) {
    // 创建插件数组
    const vitePlugins = [
        vue()
    ]
    vitePlugins.push(vueDevTools())
    return vitePlugins;
}