<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useDormitoryStore } from './stores/dormitory'

const dormitoryStore = useDormitoryStore()

onMounted(() => {
  dormitoryStore.initMockData()
  console.log('应用已启动，模拟数据已加载')
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
}

body {
  font-family: 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: #f5f7fa;
}

</style>
<!-- <template>
  <div>
    <h1>{{ appName }}</h1>
    <button @click="loadRepairs">获取报修数据</button>
    
    <div v-if="repairs.length > 0">
      <h3>报修列表：</h3>
      <ul>
        <li v-for="item in repairs" :key="item.id">
          {{ item.studentName }} - {{ item.dormitoryNo }} - {{ item.status }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script>
import { getRepairList } from '@/api/repair'
import { APP_NAME } from '@/config'

export default {
  data() {
    return {
      appName: APP_NAME,
      repairs: []
    }
  },
  methods: {
    async loadRepairs() {
      try {
        const res = await getRepairList()
        this.repairs = res.data
        console.log('数据加载成功:', this.repairs)
        alert('连接成功！')
      } catch (error) {
        console.error('连接失败:', error)
        alert('连接后端失败，请确保后端已启动！')
      }
    }
  }
}
</script> -->