import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
    ElAlert, ElBreadcrumb, ElBreadcrumbItem, ElButton, ElCheckbox,
    ElConfigProvider, ElDatePicker, ElDescriptions, ElDescriptionsItem,
    ElDialog, ElEmpty, ElForm, ElFormItem, ElIcon, ElInput,
    ElInputNumber, ElMenu, ElMenuItem, ElOption, ElPagination,
    ElPopover, ElRadio, ElRadioGroup, ElSelect, ElSubMenu,
    ElSwitch, ElTable, ElTableColumn, ElTag, ElTree, ElTreeSelect,
    ElLoading,
} from 'element-plus'
import 'element-plus/dist/index.css'

import App from './App.vue'
import WmsDialog from './components/WmsDialog.vue'
import './styles/wms-ui.css'
import router from './router'
import './premission.js'

const app = createApp(App)
app.component('WmsDialog', WmsDialog)

app.use(createPinia())
app.use(router)
for (const component of [
    ElAlert, ElBreadcrumb, ElBreadcrumbItem, ElButton, ElCheckbox,
    ElConfigProvider, ElDatePicker, ElDescriptions, ElDescriptionsItem,
    ElDialog, ElEmpty, ElForm, ElFormItem, ElIcon, ElInput,
    ElInputNumber, ElMenu, ElMenuItem, ElOption, ElPagination,
    ElPopover, ElRadio, ElRadioGroup, ElSelect, ElSubMenu,
    ElSwitch, ElTable, ElTableColumn, ElTag, ElTree, ElTreeSelect,
]) app.component(component.name, component)
app.directive('loading', ElLoading.directive)
app.mount('#app')
