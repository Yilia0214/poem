<template>
  <router-view />
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { onMounted } from 'vue'

const userStore = useUserStore()

onMounted(async () => {
  if (userStore.token) {
    try {
      await userStore.getInfo()
    } catch (e) {
      console.log('获取用户信息失败')
    }
  }
})
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
