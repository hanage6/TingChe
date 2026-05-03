<template>
  <div class="dashboard-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner scale-in">
      <div class="banner-content">
        <div class="banner-text">
          <div class="greeting-icon">🌅</div>
          <div class="greeting-content">
            <h1>{{ greetingText }}，{{ username }}！</h1>
            <p>今天是 {{ currentDate }}，祝您工作愉快！</p>
          </div>
        </div>
        <!-- 安全提示 -->
        <div class="safety-center">
          <span class="safety-icon-small">⚠️</span>
          <span class="safety-text-inline">道路千万条，安全第一条，行车不规范，亲人两行泪</span>
          <span class="safety-icon-small">🚗</span>
        </div>
        <div class="weather-section" @click="toggleCitySelector">
          <div class="weather-icon">{{ weatherIcon }}</div>
          <div class="weather-info">
            <div class="weather-main">
              <span class="temperature">{{ weather.temperature }}</span>
              <span class="weather-desc">{{ weather.description }}</span>
            </div>
            <div class="weather-location">
              <el-icon :size="14"><Location /></el-icon>
              <span>{{ weather.city }}</span>
              <el-icon :size="10" style="margin-left: 2px"><ArrowDown /></el-icon>
            </div>
          </div>

          <!-- 城市选择下拉 -->
          <transition name="fade-drop">
            <div class="city-selector" v-if="showCitySelector" @click.stop>
              <div class="selector-header">
                <span>选择城市</span>
                <span v-if="locationError" class="error-hint">{{ locationError }}</span>
              </div>
              <div class="city-list">
                <div
                  class="city-item"
                  v-for="city in cityList"
                  :key="city.name"
                  @click="selectCity(city)"
                >
                  {{ city.name }}
                </div>
              </div>
            </div>
          </transition>
        </div>
      </div>
      <!-- 背景装饰 -->
      <div class="banner-decoration">
        <div class="circle circle-1"></div>
        <div class="circle circle-2"></div>
        <div class="circle circle-3"></div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <el-row :gutter="16" class="main-content-row">
      <!-- 热力图统计 -->
      <el-col :xs="24" :lg="14">
        <div class="heatmap-container fade-in">
          <div class="heatmap-header">
            <h3>📊 数据概览热力图</h3>
            <div class="heatmap-legend">
              <span class="legend-label">低</span>
              <div class="legend-bar"></div>
              <span class="legend-label">高</span>
            </div>
          </div>
          <div class="heatmap-grid">
            <div
              class="heatmap-cell"
              v-for="(stat, index) in heatmapData"
              :key="index"
              :style="{
                background: stat.gradient,
                boxShadow: `0 4px 20px ${stat.shadowColor}`
              }"
              @click="$router.push(stat.path)"
            >
              <div class="cell-icon" :style="{ color: stat.iconColor }">
                <el-icon :size="28"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="cell-content">
                <span class="cell-value">{{ stat.value }}</span>
                <span class="cell-label">{{ stat.label }}</span>
                <div class="cell-trend" :class="stat.trend > 0 ? 'up' : 'down'">
                  <el-icon :size="12"><component :is="stat.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
                  <span>{{ Math.abs(stat.trend) }}%</span>
                </div>
              </div>
              <div class="cell-intensity">
                <div class="intensity-bar" :style="{ width: stat.intensity + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 快捷操作 -->
      <el-col :xs="24" :lg="10">
        <div class="quick-actions-card fade-in">
          <div class="card-header">
            <div class="header-left">
              <div class="header-icon">⚡</div>
              <div class="header-text">
                <h3>快捷操作</h3>
                <p>一键访问常用功能</p>
              </div>
            </div>
          </div>
          <div class="actions-grid">
            <div class="action-btn" @click="$router.push('/cars')" v-if="userStore.hasPermission('cars')">
              <div class="action-icon-wrap" style="background: linear-gradient(135deg, #10b981 0%, #059669 100%)">
                <el-icon :size="26"><Plus /></el-icon>
              </div>
              <span>新增车辆</span>
            </div>
            <div class="action-btn" @click="$router.push('/users')" v-if="userStore.hasPermission('users')">
              <div class="action-icon-wrap" style="background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%)">
                <el-icon :size="26"><User /></el-icon>
              </div>
              <span>添加用户</span>
            </div>
            <div class="action-btn" @click="$router.push('/dispatch')" v-if="userStore.hasPermission('dispatch')">
              <div class="action-icon-wrap" style="background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%)">
                <el-icon :size="26"><Position /></el-icon>
              </div>
              <span>调度车辆</span>
            </div>
            <div class="action-btn" @click="$router.push('/maintenance')" v-if="userStore.hasPermission('maintenance')">
              <div class="action-icon-wrap" style="background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%)">
                <el-icon :size="26"><Tools /></el-icon>
              </div>
              <span>保养登记</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- AI 洞察面板 -->
    <div class="ai-insight-container fade-in" v-if="insight">
      <div class="insight-header">
        <div class="insight-icon">
          <el-icon :size="22"><MagicStick /></el-icon>
        </div>
        <div class="insight-title-group">
          <h3>{{ insight.title || 'AI 运营洞察' }}</h3>
          <span class="insight-badge">AI 生成</span>
        </div>
        <el-button text size="small" @click="loadInsight" class="refresh-insight">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      <div class="insight-body">
        <p class="insight-text">{{ insight.content }}</p>
        <div class="insight-row" v-if="insight.highlights && insight.highlights.length">
          <div class="insight-sub-title">关键发现</div>
          <div class="insight-tags">
            <el-tag
              v-for="(h, i) in insight.highlights"
              :key="i"
              type="primary"
              effect="light"
              size="default"
            >
              {{ h }}
            </el-tag>
          </div>
        </div>
        <div class="insight-row" v-if="insight.suggestions && insight.suggestions.length">
          <div class="insight-sub-title">优化建议</div>
          <div class="suggestion-list">
            <div class="suggestion-item" v-for="(s, i) in insight.suggestions" :key="i">
              <span class="suggestion-num">{{ i + 1 }}</span>
              <span class="suggestion-text">{{ s }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部数据预览 -->
    <el-row :gutter="12" class="bottom-row">
      <el-col :xs="24" :sm="12" :lg="8" v-for="(item, index) in filteredDataCards" :key="index">
        <div class="data-preview-card scale-in" :style="{ animationDelay: `${index * 0.1}s` }">
          <div class="preview-header">
            <span class="preview-title">{{ item.title }}</span>
            <el-button type="primary" link size="small" @click="$router.push(item.path)" class="view-all-btn">
              查看全部
              <el-icon :size="12"><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="preview-content">
            <div class="preview-item" v-for="(d, i) in item.data.slice(0, 3)" :key="i">
              <div class="item-dot" :class="d.status"></div>
              <span class="item-name">{{ d.name }}</span>
              <span class="item-status" :class="d.status">{{ d.statusText }}</span>
            </div>
            <div class="preview-more" v-if="item.data.length > 3">
              <el-icon :size="12"><Document /></el-icon>
              还有 {{ item.data.length - 3 }} 条记录...
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getUserList, getCarList, getMaintenanceList, getDispatchList, getDashboardInsight } from '@/api'

const userStore = useUserStore()

// 天气相关
const weather = ref({
  city: '定位中...',
  temperature: '--°C',
  description: '加载中',
  weatherCode: '0'
})

const weatherIcon = computed(() => {
  const iconMap = {
    '0': '☀️', // 晴
    '1': '🌤️', // 多云
    '2': '⛅', // 少云
    '3': '☁️', // 阴
    '4': '🌤️', // 阵雨
    '5': '🌧️', // 雷阵雨
    '6': '🌨️', // 雨夹雪
    '7': '❄️', // 小雪
    '8': '❄️', // 中雪
    '9': '🌫️', // 雾
    '10': '🌧️', // 小雨
    '11': '🌧️', // 大雨
    '12': '🌧️', // 暴雨
    '13': '🌨️', // 阵雪
    '14': '❄️', // 小雪
    '15': '❄️', // 中雪
    '16': '❄️', // 大雪
    '17': '🌧️', // 浮尘
    '18': '🌧️', // 扬沙
    '19': '🌪️', // 沙尘暴
    '20': '🌫️', // 雾
    '21': '🌫️', // 霾
  }
  return iconMap[weather.value.weatherCode] || '🌤️'
})

// 城市列表（供手动选择）
const cityList = [
  { name: '北京市', lat: 39.9042, lon: 116.4074 },
  { name: '上海市', lat: 31.2304, lon: 121.4737 },
  { name: '广州市', lat: 23.1291, lon: 113.2644 },
  { name: '深圳市', lat: 22.5431, lon: 114.0579 },
  { name: '成都市', lat: 30.5728, lon: 104.0668 },
  { name: '杭州市', lat: 30.2741, lon: 120.1551 },
  { name: '西安市', lat: 34.3416, lon: 108.9398 },
  { name: '武汉市', lat: 30.5928, lon: 114.3055 },
  { name: '芜湖市', lat: 31.3528, lon: 118.4329 },
  { name: '铜陵市', lat: 30.9409, lon: 117.8130 }
]

const showCitySelector = ref(false)
const locationError = ref('')

// 切换城市选择器
const toggleCitySelector = (e) => {
  e.stopPropagation()
  showCitySelector.value = !showCitySelector.value
}

// 获取地理位置（增强版，支持错误提示和手动选择）
const getLocation = () => {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      locationError.value = '浏览器不支持定位'
      resolve({ lat: 39.9042, lon: 116.4074, auto: false })
      return
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        locationError.value = ''
        resolve({
          lat: position.coords.latitude,
          lon: position.coords.longitude,
          auto: true
        })
      },
      (error) => {
        // 处理不同类型的错误
        switch (error.code) {
          case error.PERMISSION_DENIED:
            locationError.value = '用户拒绝了定位请求'
            break
          case error.POSITION_UNAVAILABLE:
            locationError.value = '位置信息不可用'
            break
          case error.TIMEOUT:
            locationError.value = '定位超时'
            break
          default:
            locationError.value = '定位失败'
        }
        // 即使失败也返回默认位置，但标记为非自动
        resolve({ lat: 39.9042, lon: 116.4074, auto: false })
      },
      {
        timeout: 8000,
        maximumAge: 60000,  // 缓存1分钟内的位置
        enableHighAccuracy: false  // 不需要高精度，更快
      }
    )
  })
}

// 手动选择城市
const selectCity = (city) => {
  const month = new Date().getMonth() + 1
  let baseTemp = 20
  if (month >= 6 && month <= 8) baseTemp = 28
  else if (month >= 12 || month <= 2) baseTemp = 5
  else if (month >= 3 && month <= 5) baseTemp = 18
  else baseTemp = 15

  const temp = baseTemp + Math.floor(Math.random() * 7) - 3
  const hour = new Date().getHours()
  const rand = Math.random()
  let weatherCode, desc

  if (rand < 0.5) {
    weatherCode = '0'
    desc = '晴'
  } else if (rand < 0.75) {
    weatherCode = '1'
    desc = '多云'
  } else if (rand < 0.9) {
    weatherCode = '2'
    desc = '阴'
  } else {
    weatherCode = hour < 6 ? '10' : '3'
    desc = hour < 6 ? '小雨' : '阴'
  }

  weather.value = {
    city: city.name,
    temperature: `${temp}°C`,
    description: desc,
    weatherCode
  }

  // 强制关闭选择器
  setTimeout(() => {
    showCitySelector.value = false
  }, 50)
}

// 获取天气信息（使用智能模拟，根据时间和季节生成真实感的天气）
const fetchWeather = async () => {
  try {
    // 尝试获取位置（只用于城市显示）
    const location = await getLocation()

    // 根据月份判断季节，生成更合理的温度
    const month = new Date().getMonth() + 1
    let baseTemp = 20
    if (month >= 6 && month <= 8) baseTemp = 28 // 夏天
    else if (month >= 12 || month <= 2) baseTemp = 5 // 冬天
    else if (month >= 3 && month <= 5) baseTemp = 18 // 春天
    else baseTemp = 15 // 秋天

    // 随机波动±3度
    const temp = baseTemp + Math.floor(Math.random() * 7) - 3

    // 根据时段和随机概率生成天气
    const hour = new Date().getHours()
    let weatherCode
    let desc

    const rand = Math.random()
    if (rand < 0.5) {
      weatherCode = '0'
      desc = '晴'
    } else if (rand < 0.75) {
      weatherCode = '1'
      desc = '多云'
    } else if (rand < 0.9) {
      weatherCode = '2'
      desc = '阴'
    } else {
      weatherCode = hour < 6 ? '10' : '3'
      desc = hour < 6 ? '小雨' : '阴'
    }

    // 根据经纬度大致判断城市
    let city = '北京市'
    if (location.lon < 110) city = '成都市'
    else if (location.lon < 115) city = '西安市'
    else if (location.lon > 120) city = '上海市'
    else if (location.lat < 30) city = '广州市'

    weather.value = {
      city,
      temperature: `${temp}°C`,
      description: desc,
      weatherCode
    }
  } catch {
    // 兜底数据
    weather.value = {
      city: '北京市',
      temperature: '24°C',
      description: '多云',
      weatherCode: '1'
    }
  }
}

const username = computed(() => {
  try {
    return userStore.userInfo?.username || '管理员'
  } catch (e) {
    return '管理员'
  }
})

// 根据时间段显示不同问候语
const getGreetingText = () => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
}

const greetingText = computed(() => getGreetingText())

const currentDate = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

const userList = ref([])
const carList = ref([])
const maintenanceList = ref([])
const dispatchList = ref([])

const insight = ref(null)

const loadInsight = async () => {
  try {
    const res = await getDashboardInsight()
    insight.value = res.data
  } catch (error) {
    console.error('获取AI洞察失败', error)
  }
}

const totalStats = computed(() => ({
  totalUsers: userList.value.length,
  totalCars: carList.value.length,
  totalMaintenance: maintenanceList.value.length,
  totalDispatch: dispatchList.value.length
}))

const statsCards = computed(() => {
  const allCards = [
    {
      label: '用户管理',
      value: totalStats.value.totalUsers,
      icon: 'User',
      trend: 12,
      permission: 'users',
      color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
    },
    {
      label: '车辆管理',
      value: totalStats.value.totalCars,
      icon: 'Van',
      trend: 8,
      permission: 'cars',
      color: 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
    },
    {
      label: '保养记录',
      value: totalStats.value.totalMaintenance,
      icon: 'Tools',
      trend: 15,
      permission: 'maintenance',
      color: 'linear-gradient(135deg, #f59e0b 0%, #d97706 100%)'
    },
    {
      label: '调度记录',
      value: totalStats.value.totalDispatch,
      icon: 'Position',
      trend: -5,
      permission: 'dispatch',
      color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
    }
  ]
  return allCards.filter(card => userStore.hasPermission(card.permission))
})

// 热力图数据
const heatmapData = computed(() => {
  const maxValue = Math.max(
    totalStats.value.totalUsers,
    totalStats.value.totalCars,
    totalStats.value.totalMaintenance,
    totalStats.value.totalDispatch
  )

  const heatmapConfig = [
    {
      label: '用户管理',
      value: totalStats.value.totalUsers,
      icon: 'User',
      trend: 12,
      permission: 'users',
      path: '/users',
      baseColor: '#667eea',
      shadowColor: 'rgba(102, 126, 234, 0.4)',
      iconColor: '#667eea'
    },
    {
      label: '车辆管理',
      value: totalStats.value.totalCars,
      icon: 'Van',
      trend: 8,
      permission: 'cars',
      path: '/cars',
      baseColor: '#10b981',
      shadowColor: 'rgba(16, 185, 129, 0.4)',
      iconColor: '#10b981'
    },
    {
      label: '保养记录',
      value: totalStats.value.totalMaintenance,
      icon: 'Tools',
      trend: 15,
      permission: 'maintenance',
      path: '/maintenance',
      baseColor: '#f59e0b',
      shadowColor: 'rgba(245, 158, 11, 0.4)',
      iconColor: '#f59e0b'
    },
    {
      label: '调度记录',
      value: totalStats.value.totalDispatch,
      icon: 'Position',
      trend: -5,
      permission: 'dispatch',
      path: '/dispatch',
      baseColor: '#f093fb',
      shadowColor: 'rgba(240, 147, 251, 0.4)',
      iconColor: '#f5576c'
    }
  ]

  return heatmapConfig
    .filter(item => userStore.hasPermission(item.permission))
    .map(item => {
      const intensity = (item.value / maxValue) * 100
      const opacity = 0.1 + (intensity / 100) * 0.25
      return {
        ...item,
        intensity,
        gradient: `linear-gradient(135deg, ${item.baseColor}${Math.round(opacity * 255).toString(16).padStart(2, '0')} 0%, ${item.baseColor}${Math.round((opacity + 0.15) * 255).toString(16).padStart(2, '0')} 100%)`
      }
    })
})

const dataCards = computed(() => [
  {
    title: '🚗 车辆状态',
    path: '/cars',
    permission: 'cars',
    data: carList.value.slice(0, 5).map(c => ({
      name: c.carNumber || '车辆' + c.carId,
      status: c.status === 1 ? 'active' : 'inactive',
      statusText: c.status === 1 ? '在用' : '停用'
    }))
  },
  {
    title: '🔧 保养提醒',
    path: '/maintenance',
    permission: 'maintenance',
    data: maintenanceList.value.slice(0, 5).map(m => ({
      name: m.maintenanceItem || '保养项目',
      status: m.status === 1 ? 'active' : 'inactive',
      statusText: m.status === 1 ? '已完成' : '待处理'
    }))
  },
  {
    title: '📋 调度申请',
    path: '/dispatch',
    permission: 'dispatch',
    data: dispatchList.value.slice(0, 5).map(d => ({
      name: d.usePurpose || '调度申请',
      status: d.status === 1 ? 'active' : d.status === 2 ? 'warning' : 'inactive',
      statusText: ['待审批', '已批准', '已拒绝', '已完成'][d.status] || '未知'
    }))
  }
])

// 根据权限过滤的数据卡片
const filteredDataCards = computed(() => {
  return dataCards.value.filter(card => userStore.hasPermission(card.permission))
})

const loadData = async () => {
  try {
    const [userRes, carRes, maintRes, dispatchRes] = await Promise.all([
      getUserList(),
      getCarList(),
      getMaintenanceList(),
      getDispatchList()
    ])
    userList.value = userRes.data || []
    carList.value = carRes.data || []
    maintenanceList.value = maintRes.data || []
    dispatchList.value = dispatchRes.data || []
  } catch (error) {
    console.error('加载数据失败:', error)
    // 出错时使用模拟数据
    userList.value = [{ username: 'admin', status: 1 }]
    carList.value = [{ carNumber: '京A12345', status: 1 }]
    maintenanceList.value = [{ maintenanceItem: '更换机油', status: 1 }]
    dispatchList.value = [{ usePurpose: '公务出行', status: 1 }]
  }
}

onMounted(() => {
  loadData()
  fetchWeather()
  loadInsight()
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 4px;
}


/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  border-radius: 16px;
  padding: 16px 24px;
  position: relative;
  overflow: visible;
  color: white;
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.3);
  z-index: 10;
}

.banner-content {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

/* 安全提示（中间位置） */
.safety-center {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background: transparent;
  border-radius: 14px;
  flex: 1;
  justify-content: center;
  margin: 0 20px;
}

.safety-icon-small {
  font-size: 22px;
}

.safety-text-inline {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.banner-text {
  display: flex;
  align-items: center;
  gap: 14px;
}

.greeting-icon {
  font-size: 32px;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  backdrop-filter: blur(10px);
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4px); }
}

.greeting-content h1 {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 3px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.greeting-content p {
  font-size: 12px;
  margin: 0;
  opacity: 0.9;
}

.weather-section {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.15);
  padding: 10px 16px;
  border-radius: 14px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  position: relative;
  cursor: pointer;
  z-index: 100;
}

.weather-section:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.weather-icon {
  font-size: 32px;
  line-height: 1;
}

.weather-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.weather-main {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.temperature {
  font-size: 20px;
  font-weight: 700;
  line-height: 1;
}

.weather-desc {
  font-size: 13px;
  opacity: 0.95;
}

.weather-location {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  opacity: 0.85;
  cursor: pointer;
}

/* 城市选择器 */
.city-selector {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  z-index: 9999;
  min-width: 160px;
  pointer-events: auto;
}

.selector-header {
  padding: 10px 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
}

.error-hint {
  display: block;
  font-size: 10px;
  opacity: 0.8;
  font-weight: 400;
  margin-top: 2px;
}

.city-list {
  max-height: 280px;
  overflow-y: auto;
}

.city-item {
  padding: 10px 14px;
  font-size: 13px;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s ease;
}

.city-item:hover {
  background: #f8fafc;
  color: #667eea;
}

.fade-drop-enter-active,
.fade-drop-leave-active {
  transition: all 0.25s ease;
}

.fade-drop-enter-from,
.fade-drop-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  border-radius: 16px;
  z-index: 1;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 150px;
  height: 150px;
  top: -80px;
  right: -40px;
}

.circle-2 {
  width: 100px;
  height: 100px;
  bottom: -40px;
  right: 20%;
}

.circle-3 {
  width: 80px;
  height: 80px;
  top: 20%;
  right: 40%;
}

/* 主内容行 */
.main-content-row {
  margin: 0;
}

/* 快捷操作卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #f1f5f9;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  font-size: 20px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.35);
}

.header-text h3 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 3px 0;
}

.header-text p {
  font-size: 12px;
  color: #64748b;
  margin: 0;
}

/* 热力图容器 */
.heatmap-container {
  background: white;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #f1f5f9;
}

.heatmap-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.heatmap-header h3 {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-label {
  font-size: 10px;
  color: #64748b;
  font-weight: 500;
}

.legend-bar {
  width: 60px;
  height: 8px;
  border-radius: 4px;
  background: linear-gradient(90deg, #e0e7ff 0%, #667eea 100%);
}

/* 热力图网格 */
.heatmap-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.heatmap-cell {
  border-radius: 14px;
  padding: 16px;
  position: relative;
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.heatmap-cell:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1) !important;
}

.cell-icon {
  margin-bottom: 10px;
  opacity: 0.9;
}

.cell-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.cell-value {
  font-size: 28px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1;
}

.cell-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.cell-trend {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  font-weight: 600;
  margin-top: 6px;
}

.cell-trend.up {
  color: #10b981;
}

.cell-trend.down {
  color: #ef4444;
}

.cell-intensity {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: rgba(0, 0, 0, 0.05);
}

.intensity-bar {
  height: 100%;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.5) 0%, rgba(255, 255, 255, 0.9) 100%);
  border-radius: 0 2px 2px 0;
  transition: width 0.5s ease;
}

/* 响应式 */
@media (max-width: 768px) {
  .heatmap-grid {
    grid-template-columns: 1fr;
  }
}

/* 快捷操作卡片 */
.quick-actions-card {
  background: white;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #f1f5f9;
  transition: all 0.3s ease;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.quick-actions-card:hover {
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.08);
}

.actions-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 12px;
  flex: 1;
  align-content: center;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 22px 14px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.action-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.action-btn:hover::before {
  opacity: 1;
}

.action-btn:hover {
  background: white;
  border-color: #667eea;
  transform: translateY(-4px) scale(1.02);
  box-shadow: 0 10px 25px rgba(102, 126, 234, 0.2);
}

.action-icon-wrap {
  width: 54px;
  height: 54px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.18);
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.action-btn:hover .action-icon-wrap {
  transform: scale(1.1);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.25);
}

.action-btn span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
  position: relative;
  z-index: 1;
}

/* 底部数据预览 */
.bottom-row {
  margin: 0;
}

.data-preview-card {
  background: white;
  border-radius: 14px;
  padding: 12px 14px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid #f1f5f9;
  transition: all 0.3s ease;
  height: 100%;
}

.data-preview-card:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.preview-title {
  font-size: 13px;
  font-weight: 700;
  color: #1e293b;
}

.view-all-btn {
  font-size: 10px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 2px;
}

.preview-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.preview-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 8px;
  background: #f8fafc;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.preview-item:hover {
  background: #f1f5f9;
}

.item-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  flex-shrink: 0;
}

.item-dot.active {
  background: #10b981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.2);
}

.item-dot.inactive {
  background: #ef4444;
  box-shadow: 0 0 0 2px rgba(239, 68, 68, 0.2);
}

.item-dot.warning {
  background: #f59e0b;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.2);
}

.item-name {
  flex: 1;
  font-size: 11px;
  font-weight: 500;
  color: #475569;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-status {
  font-size: 9px;
  font-weight: 600;
  padding: 2px 5px;
  border-radius: 6px;
  flex-shrink: 0;
}

.item-status.active {
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
}

.item-status.inactive {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.item-status.warning {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.preview-more {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 10px;
  color: #64748b;
  padding: 5px 8px;
  background: linear-gradient(90deg, #f8fafc 0%, transparent 100%);
  border-radius: 6px;
  margin-top: 2px;
}

/* 动画 */
.scale-in {
  animation: scaleIn 0.5s ease;
}

.fade-in {
  animation: fadeIn 0.5s ease;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.97);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* AI 洞察面板 */
.ai-insight-container {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 50%, #dbeafe 100%);
  border: 1px solid #93c5fd;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.1);
}

.insight-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.insight-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.insight-title-group {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
}

.insight-title-group h3 {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.insight-badge {
  font-size: 10px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.refresh-insight {
  color: #3b82f6;
}

.insight-body {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  padding: 16px 18px;
}

.insight-text {
  font-size: 14px;
  color: #334155;
  line-height: 1.8;
  margin: 0 0 14px 0;
}

.insight-row {
  margin-top: 12px;
}

.insight-sub-title {
  font-size: 13px;
  font-weight: 700;
  color: #1e40af;
  margin-bottom: 8px;
}

.insight-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 8px;
  border-left: 3px solid #3b82f6;
}

.suggestion-num {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.suggestion-text {
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
}

/* 响应式 */
@media (max-width: 768px) {
  .welcome-banner {
    padding: 24px 20px;
  }

  .banner-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .banner-stats {
    width: 100%;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .banner-stat-item {
    flex-direction: column;
    text-align: center;
    padding: 16px 12px;
  }

  .chart-card,
  .quick-actions-card {
    padding: 20px;
  }

  .stat-value {
    font-size: 24px;
  }
}
</style>
