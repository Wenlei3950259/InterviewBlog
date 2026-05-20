<script setup>
import { onMounted } from 'vue'
import { useThemeStore } from './stores/theme'
import AppHeader from './components/AppHeader.vue'
import AppFooter from './components/AppFooter.vue'
import AiDock from './components/AiDock.vue'

const theme = useThemeStore()
onMounted(() => theme.apply())
</script>

<template>
  <div class="layout">
    <AppHeader />
    <main class="main">
      <router-view v-slot="{ Component }">
        <transition name="route" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <AppFooter />
    <AiDock />
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.main { flex: 1; padding: 32px 0 80px; }
</style>
