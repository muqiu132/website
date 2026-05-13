<template>
  <el-table :data="repairs" stripe>
    <el-table-column prop="dormitory" label="宿舍" width="120" />
    <el-table-column prop="type" label="故障类型" width="120">
      <template #default="{ row }">
        {{ getTypeName(row.type) }}
      </template>
    </el-table-column>
    <el-table-column prop="description" label="故障描述" />
    <el-table-column prop="createTime" label="提交时间" width="160" />
    <el-table-column v-if="showActions" label="操作" width="150">
      <template #default="{ row }">
        <el-button size="small" type="primary" @click="$emit('process', row)">
          处理
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
defineProps({
  repairs: {
    type: Array,
    default: () => []
  },
  showActions: {
    type: Boolean,
    default: true
  }
})

defineEmits(['process'])

const getTypeName = (type) => {
  const types = {
    circuit: '电路故障',
    meter: '电表故障',
    socket: '插座损坏',
    light: '照明故障',
    other: '其他'
  }
  return types[type] || type
}
</script>