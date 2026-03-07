import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
  ElButton,
  ElCheckbox,
  ElDatePicker,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElInputNumber,
  ElOption,
  ElRadio,
  ElRadioGroup,
  ElSelect,
  ElSkeleton,
  ElStep,
  ElSteps,
  ElSwitch,
  ElTabPane,
  ElTabs,
  ElTag,
  ElTimePicker,
  ElUpload
} from 'element-plus'
import './element-plus-styles'
import {
  ArrowRight,
  CircleCloseFilled,
  Food,
  HomeFilled,
  List,
  Loading,
  Minus,
  Picture,
  Plus,
  Refresh,
  Search,
  ShoppingCart,
  User,
  UserFilled,
  Warning
} from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import { debounce, throttle, longPress, doubleTap, touchFeedback } from './directives/touch'

const app = createApp(App)

const elementComponents = [
  ElButton,
  ElCheckbox,
  ElDatePicker,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElInputNumber,
  ElOption,
  ElRadio,
  ElRadioGroup,
  ElSelect,
  ElSkeleton,
  ElStep,
  ElSteps,
  ElSwitch,
  ElTabPane,
  ElTabs,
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
  ArrowRight,
  CircleCloseFilled,
  Food,
  HomeFilled,
  List,
  Loading,
  Minus,
  Picture,
  Plus,
  Refresh,
  Search,
  ShoppingCart,
  User,
  UserFilled,
  Warning
]

iconComponents.forEach((component) => {
  if (component.name) {
    app.component(component.name, component)
  }
})

app.directive('debounce', debounce)
app.directive('throttle', throttle)
app.directive('long-press', longPress)
app.directive('double-tap', doubleTap)
app.directive('touch-feedback', touchFeedback)

app.use(createPinia())
app.use(router)

app.mount('#app')
