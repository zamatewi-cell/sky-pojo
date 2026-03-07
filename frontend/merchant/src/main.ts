import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
  ElAlert,
  ElAside,
  ElButton,
  ElCard,
  ElCol,
  ElContainer,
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
  ElLink,
  ElLoadingDirective,
  ElMain,
  ElMenu,
  ElMenuItem,
  ElOption,
  ElPagination,
  ElProgress,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSelect,
  ElSwitch,
  ElTable,
  ElTableColumn,
  ElTag,
  ElTimePicker,
  ElUpload
} from 'element-plus'
import './element-plus-styles'
import {
  ArrowDown,
  ArrowUp,
  DataLine,
  FolderAdd,
  FolderOpened,
  Goods,
  List,
  Lock,
  Money,
  Plus,
  Refresh,
  Setting,
  ShoppingCart,
  User
} from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'

const app = createApp(App)

const elementComponents = [
  ElAlert,
  ElAside,
  ElButton,
  ElCard,
  ElCol,
  ElContainer,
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
  ElLink,
  ElMain,
  ElMenu,
  ElMenuItem,
  ElOption,
  ElPagination,
  ElProgress,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSelect,
  ElSwitch,
  ElTable,
  ElTableColumn,
  ElTag,
  ElTimePicker,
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
  FolderAdd,
  FolderOpened,
  Goods,
  List,
  Lock,
  Money,
  Plus,
  Refresh,
  Setting,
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
