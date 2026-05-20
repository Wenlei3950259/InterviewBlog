import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    mode: localStorage.getItem('theme') || 'light'
  }),
  actions: {
    apply() {
      document.documentElement.setAttribute('data-theme', this.mode)
    },
    toggle() {
      this.mode = this.mode === 'light' ? 'dark' : 'light'
      localStorage.setItem('theme', this.mode)
      this.apply()
    }
  }
})
