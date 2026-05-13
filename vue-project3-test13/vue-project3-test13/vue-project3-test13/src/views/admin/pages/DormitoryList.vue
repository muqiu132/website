<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>宿舍用电列表</span>
          <div>
            <el-input v-model="searchText" placeholder="搜索宿舍号" style="width: 200px" clearable />
          </div>
        </div>
      </template>
      
      <el-tabs v-model="activeBuilding" @tab-click="handleBuildingChange">
        <el-tab-pane label="A栋" name="A栋">
          <el-tabs v-model="activeFloorA" type="card">
            <el-tab-pane label="1楼" name="1">
              <el-table 
                :data="filteredData('A栋', 1)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                                <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                                  </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12"/>
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="2楼" name="2">
              <el-table 
                :data="filteredData('A栋', 2)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                                <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                                  </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="3楼" name="3">
              <el-table 
                :data="filteredData('A栋', 3)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                              <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                                  </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
        
        <el-tab-pane label="B栋" name="B栋">
          <el-tabs v-model="activeFloorB" type="card">
            <el-tab-pane label="1楼" name="1">
              <el-table 
                :data="filteredData('B栋', 1)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                              <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                                </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="2楼" name="2">
              <el-table 
                :data="filteredData('B栋', 2)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                              <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                              </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
        
        <el-tab-pane label="C栋" name="C栋">
          <el-tabs v-model="activeFloorC" type="card">
            <el-tab-pane label="1楼" name="1">
              <el-table 
                :data="filteredData('C栋', 1)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                            <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                              </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="2楼" name="2">
  <el-table 
    :data="filteredData('C栋', 2)" 
    stripe 
    style="width: 100%" 
    @expand-change="handleExpandChange" 
    row-key="id"
    max-height="500"
  >
    <el-table-column type="expand">
      <template #default="{ row }">
        <div class="expand-info">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
            <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
            <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
            <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
            <el-descriptions-item label="宿舍成员"><span>{{ roomMembers[row.id] || '点击展开加载' }}</span></el-descriptions-item>
            <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
    </el-table-column>
    
    <el-table-column prop="room" label="宿舍号" width="100" align="center" />
    <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
      <template #default="{ row }">
        <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
      </template>
    </el-table-column>
    <el-table-column prop="balance" label="余额(元)" width="100" align="center">
      <template #default="{ row }">
        <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
      </template>
    </el-table-column>
    <el-table-column prop="status" label="状态" width="80" align="center">
      <template #default="{ row }">
        <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="130" align="center" fixed="right">
      <template #default="{ row }">
        <div style="display: flex; gap: 8px; justify-content: center;">
          <el-button size="small" @click="viewDetail(row)">详情</el-button>
          <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
        </div>
      </template>
    </el-table-column>
  </el-table>
</el-tab-pane>
            <el-tab-pane label="3楼" name="3">
              <el-table 
                :data="filteredData('C栋', 3)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                                <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                                </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                    <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
        
        <el-tab-pane label="D栋" name="D栋">
          <el-tabs v-model="activeFloorD" type="card">
            <el-tab-pane label="1楼" name="1">
              <el-table 
                :data="filteredData('D栋', 1)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag>
                              </el-descriptions-item>
                        <el-descriptions-item label="宿舍成员"><span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                              </el-descriptions-item>
                        <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
                   <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="2楼" name="2">
              <el-table 
                :data="filteredData('D栋', 2)" 
                stripe 
                style="width: 100%" 
                @expand-change="handleExpandChange" 
                row-key="id"
                max-height="500"
              >
                <el-table-column type="expand">
                  <template #default="{ row }">
                    <div class="expand-info">
                      <el-descriptions :column="2" border size="small">
                        <el-descriptions-item label="所属学院"><el-tag type="info" size="small">{{ row.college }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="班级"><el-tag type="success" size="small">{{ row.className }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员"><el-tag type="warning" size="small">{{ row.counselor }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="辅导员联系方式"><el-tag type="primary" size="small">{{ getCounselorPhone(row) }}</el-tag></el-descriptions-item>
                        <el-descriptions-item label="宿舍成员">
                          <span>{{ roomMembers[row.id] || '点击展开加载' }}</span>
                            </el-descriptions-item>
                       <el-descriptions-item label="入住时间"><span>{{ row.createdDate || '2023年9月' }}</span></el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="room" label="宿舍号" width="100" align="center" />
                <el-table-column prop="power" label="功率(W)" min-width="180" align="center">
                  <template #default="{ row }">
           <el-progress :percentage="Math.min(Number(((row.power / 2000) * 100).toFixed(1)), 100)" :color="getPowerColor(row.power)" :stroke-width="12" />
                  </template>
                </el-table-column>
                <el-table-column prop="balance" label="余额(元)" width="100" align="center">
                  <template #default="{ row }">
                    <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">¥{{ row.balance }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="130" align="center" fixed="right">
                  <template #default="{ row }">
                    <div style="display: flex; gap: 8px; justify-content: center;">
                      <el-button size="small" @click="viewDetail(row)">详情</el-button>
                      <el-button size="small" type="primary" @click="sendAlert(row)">预警</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory.js'
import request from '@/utils/request'
import { addLog } from '@/utils/log'

const store = useDormitoryStore()
const dormitories = computed(() => store.dormitories)

const searchText = ref('')
const activeBuilding = ref('A栋')
const activeFloorA = ref('1')
const activeFloorB = ref('1')
const activeFloorC = ref('1')
const activeFloorD = ref('1')

const filteredData = (building, floor) => {
  let data = dormitories.value.filter(d => d.building === building && d.floor === Number(floor))
  if (searchText.value) {
    data = data.filter(d => d.room.includes(searchText.value))
  }
  return data
}

const handleBuildingChange = () => {
  if (activeBuilding.value === 'A栋') activeFloorA.value = '1'
  if (activeBuilding.value === 'B栋') activeFloorB.value = '1'
  if (activeBuilding.value === 'C栋') activeFloorC.value = '1'
  if (activeBuilding.value === 'D栋') activeFloorD.value = '1'
}

const getCounselorPhone = (row) => {
  const phoneMap = {
    '张明': '138****1234',
    '李华': '139****5678',
    '王芳': '136****9012',
    '陈强': '159****3456',
    '刘丽': '187****7890'
  }
  if (row.counselorPhone && row.counselorPhone !== '暂无') {
    return row.counselorPhone
  }
  return phoneMap[row.counselor] || '暂无'
}

const roomMembersData = ref({})
const roomMembers = ref({})

const fetchRoomMembers = async (dormId, dormNumber) => {
  if (roomMembersData.value[dormId]) return
  try {
    const res = await request.get(`/dormitory/dorm/${encodeURIComponent(dormNumber)}/members`)
    if (res.code === 200) {
      const members = res.data || []
      roomMembersData.value[dormId] = members
      roomMembers.value[dormId] = members.map(m => m.name).join(', ')
    }
  } catch (error) {
    console.error('获取宿舍成员失败:', error)
  }
}

const handleExpandChange = (row, expandedRows) => {
  if (expandedRows && expandedRows.length > 0) {
    const dormNumber = `${row.building}${row.room}`
    fetchRoomMembers(row.id, dormNumber)
  }
}

const getPowerColor = (power) => {
  if (power < 1000) return '#67C23A'
  if (power < 1500) return '#E6A23C'
  return '#F56C6C'
}

const getStatusName = (status) => {
  const names = { normal: '正常', low: '低电量', warning: '预警', danger: '跳闸' }
  return names[status] || status
}

const getStatusType = (status) => {
  const types = { normal: 'success', low: 'warning', warning: 'danger', danger: 'danger' }
  return types[status] || 'info'
}

const viewDetail = (dorm) => {
  ElMessage.info(`${dorm.building}${dorm.room} - ${dorm.college} ${dorm.className} 辅导员:${dorm.counselor}`)
}

const sendAlert = async (dorm) => {
  const alertData = {
    dormitory: `${dorm.building}${dorm.room}`,
    type: 'high_power',
    power: dorm.power,
    alertDate: new Date().toISOString().slice(0, 10)
  }
  try {
    await request.post('/dormitory/alerts/record', alertData)
    await addLog('发送预警', '宿舍管理', `向 ${dorm.building}${dorm.room} 发送用电预警通知，功率：${dorm.power}W`)
    ElMessage.warning(`已向 ${dorm.building}${dorm.room} 发送预警通知，并抄送给辅导员${dorm.counselor}`)
  } catch (error) {
    console.error('发送预警失败:', error)
    ElMessage.error('发送预警失败')
  }
}

onMounted(async () => {
  await store.loadDormitories()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.expand-info {
  padding: 15px 20px;
  background-color: #fafafa;
  border-radius: 8px;
}
:deep(.el-tabs--card) {
  margin-top: 10px;
}
</style>