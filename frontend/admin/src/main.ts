import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
  ElAlert,
  ElAside,
  ElAvatar,
  ElButton,
  ElCard,
  ElCol,
  ElContainer,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElDropdown,
  ElDropdownItem,
  ElDropdownMenu,
  ElForm,
  ElFormItem,
  ElHeader,
  ElIcon,
  ElImage,
  ElInput,
  ElInputNumber,
  ElLoadingDirective,
  ElMain,
  ElMenu,
  ElMenuItem,
  ElPagination,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSwitch,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
  ElUpload
} from 'element-plus'
import './element-plus-styles'
import {
  ArrowDown,
  ArrowUp,
  DataLine,
  Goods,
  List,
  Lock,
  Money,
  Plus,
  Setting,
  Shop,
  ShoppingCart,
  User
} from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'

const app = createApp(App)

const elementComponents = [
  ElAlert,
  ElAside,
  ElAvatar,
  ElButton,
  ElCard,
  ElCol,
  ElContainer,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElDropdown,
  ElDropdownItem,
  ElDropdownMenu,
  ElForm,
  ElFormItem,
  ElHeader,
  ElIcon,
  ElImage,
  ElInput,
  ElInputNumber,
  ElMain,
  ElMenu,
  ElMenuItem,
  ElPagination,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSwitch,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
  ElUpload
]

elementComponents.forEach((component) => {
  if (component.name) {
    app.component(component.name, component)
  }
})

const iconComponents = [
  ArrowDown,
  ArrowUp,
  DataLine,
  Goods,
  List,
  Lock,
  Money,
  Plus,
  Setting,
  Shop,
  ShoppingCart,
  User
]

iconComponents.forEach((component) => {
  if (component.name) {
    app.component(component.name, component)
  }
})

app.directive('loading', ElLoadingDirective)

app.use(createPinia())
app.use(router)

app.mount('#app')
