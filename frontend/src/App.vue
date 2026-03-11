<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
import { useUserStore } from '@/store/user'

export default {
  name: 'App',
  setup() {
    const userStore = useUserStore()
    let pollingInterval = null

    const startPolling = () => {
      // Poll for unread messages every 30 seconds
      pollingInterval = setInterval(() => {
        if (userStore.isLoggedIn) {
          userStore.fetchUnreadCount()
        }
      }, 30000)
    }

    // Lifecycle hooks will be handled by the root component
    return {
      startPolling
    }
  },
  mounted() {
    // Initial fetch and start polling
    const { useUserStore } = require('@/store/user')
    const userStore = useUserStore()

    if (userStore.isLoggedIn) {
      userStore.fetchUnreadCount()
    }

    this.startPolling()
  },
  beforeUnmount() {
    if (this.pollingInterval) {
      clearInterval(this.pollingInterval)
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

#app {
  height: 100%;
}

a {
  text-decoration: none;
  color: inherit;
}
</style>
