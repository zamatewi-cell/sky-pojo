import type { DirectiveBinding } from 'vue'

// 防抖指令
export const debounce = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    let timer: NodeJS.Timeout | null = null
    const delay = binding.arg ? parseInt(binding.arg) : 300

    el.addEventListener('click', () => {
      if (timer) clearTimeout(timer)
      el.style.pointerEvents = 'none'
      timer = setTimeout(() => {
        el.style.pointerEvents = 'auto'
      }, delay)
    })
  }
}

// 节流指令
export const throttle = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    let lastTime = 0
    const delay = binding.arg ? parseInt(binding.arg) : 300

    el.addEventListener('click', () => {
      const now = Date.now()
      if (now - lastTime < delay) return
      lastTime = now
      binding.value()
    })
  }
}

// 长按指令
export const longPress = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    let timer: NodeJS.Timeout | null = null
    const duration = binding.arg ? parseInt(binding.arg) : 800

    const start = (e: Event) => {
      if (e.type === 'click' && (e as MouseEvent).button !== 0) return
      timer = setTimeout(() => {
        binding.value()
      }, duration)
    }

    const cancel = () => {
      if (timer) {
        clearTimeout(timer)
        timer = null
      }
    }

    el.addEventListener('mousedown', start)
    el.addEventListener('touchstart', start)
    el.addEventListener('click', cancel)
    el.addEventListener('mouseout', cancel)
    el.addEventListener('touchend', cancel)
    el.addEventListener('touchcancel', cancel)
  },
  unmounted(el: HTMLElement) {
    el.removeEventListener('mousedown', () => {})
    el.removeEventListener('touchstart', () => {})
    el.removeEventListener('click', () => {})
    el.removeEventListener('mouseout', () => {})
    el.removeEventListener('touchend', () => {})
    el.removeEventListener('touchcancel', () => {})
  }
}

// 双击指令
export const doubleTap = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    let lastTapTime = 0
    const delay = binding.arg ? parseInt(binding.arg) : 300

    el.addEventListener('click', (e: Event) => {
      const currentTime = Date.now()
      const tapLength = currentTime - lastTapTime
      if (tapLength < delay && tapLength > 0) {
        binding.value(e)
      }
      lastTapTime = currentTime
    })
  }
}

// 触摸反馈指令
export const touchFeedback = {
  mounted(el: HTMLElement) {
    el.style.transition = 'transform 0.1s, opacity 0.1s'

    const touchStart = () => {
      el.style.transform = 'scale(0.97)'
      el.style.opacity = '0.8'
    }

    const touchEnd = () => {
      el.style.transform = 'scale(1)'
      el.style.opacity = '1'
    }

    el.addEventListener('touchstart', touchStart)
    el.addEventListener('mousedown', touchStart)
    el.addEventListener('touchend', touchEnd)
    el.addEventListener('mouseup', touchEnd)
    el.addEventListener('mouseleave', touchEnd)
    el.addEventListener('touchcancel', touchEnd)
  },
  unmounted(el: HTMLElement) {
    el.removeEventListener('touchstart', () => {})
    el.removeEventListener('mousedown', () => {})
    el.removeEventListener('touchend', () => {})
    el.removeEventListener('mouseup', () => {})
    el.removeEventListener('mouseleave', () => {})
    el.removeEventListener('touchcancel', () => {})
  }
}
