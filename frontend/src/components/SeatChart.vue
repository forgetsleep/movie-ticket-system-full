<template>
  <div class="seat-chart-brutalist">
    <!-- Screen -->
    <div class="screen-container">
      <div class="screen-label">银幕 SCREEN</div>
      <div class="screen-line"></div>
    </div>

    <!-- Seats Container -->
    <div class="seats-container" :style="`--cols: ${cols}`">
      <!-- 列号 (顶部) -->
      <div class="column-labels">
        <div class="column-spacer"></div>
        <div
          v-for="col in cols"
          :key="`col-${col}`"
          class="column-number"
        >
          {{ col }}
        </div>
      </div>

      <!-- 座位行 -->
      <div
        v-for="(row, rowIndex) in seats"
        :key="`row-${rowIndex}`"
        class="seat-row"
      >
        <!-- 行号 (左侧) -->
        <div class="row-number">
          {{ String.fromCharCode(65 + rowIndex) }}
        </div>

        <!-- 座位 -->
        <div
          v-for="(seat, colIndex) in row"
          :key="`${rowIndex}-${colIndex}`"
          :class="['seat', getSeatClass(seat)]"
          @click="toggleSeat(seat)"
          :title="`${String.fromCharCode(65 + rowIndex)}排${seat.col}座`"
        >
        </div>
      </div>
    </div>

    <!-- Legend -->
    <div class="legend">
      <div class="legend-item">
        <div class="legend-seat available"></div>
        <span class="legend-text">可选</span>
      </div>
      <div class="legend-item">
        <div class="legend-seat selected"></div>
        <span class="legend-text">已选</span>
      </div>
      <div class="legend-item">
        <div class="legend-seat sold"></div>
        <span class="legend-text">已售</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  rows: {
    type: Number,
    default: 8
  },
  cols: {
    type: Number,
    default: 10
  },
  availableSeats: {
    type: Array,
    default: () => []
  },
  modelValue: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue'])

// 生成座位二维数组
const seats = computed(() => {
  const result = []
  // 后端返回的座位是从1开始编号的，所以这里也从1开始
  for (let row = 1; row <= props.rows; row++) {
    const rowData = []
    for (let col = 1; col <= props.cols; col++) {
      rowData.push({
        row,
        col,
        status: getSeatStatus(row, col)
      })
    }
    result.push(rowData)
  }
  return result
})

// 扁平化座位数组用于渲染
const flatSeats = computed(() => {
  return seats.value.flat()
})

// 获取座位状态
const getSeatStatus = (row, col) => {
  const availableSeat = props.availableSeats.find(s => {
    return s.seatRow === row && s.seatCol === col && s.status === 1
  })

  // 如果在可用列表中，则可选；否则已售
  return availableSeat !== undefined ? 'available' : 'sold'
}

// 获取座位CSS类
const getSeatClass = (seat) => {
  const isSelected = props.modelValue.some(
    s => s.row === seat.row && s.col === seat.col
  )

  return {
    'seat-available': seat.status === 'available',
    'seat-sold': seat.status === 'sold',
    'seat-selected': isSelected
  }
}

// 切换座位选择
const toggleSeat = (seat) => {
  if (seat.status === 'sold') return

  const existingIndex = props.modelValue.findIndex(
    s => s.row === seat.row && s.col === seat.col
  )

  if (existingIndex >= 0) {
    // 取消选择
    const newValue = [...props.modelValue]
    newValue.splice(existingIndex, 1)
    emit('update:modelValue', newValue)
  } else {
    // 添加选择（最多6个座位）
    if (props.modelValue.length >= 6) {
      alert('最多只能选择6个座位')
      return
    }
    emit('update:modelValue', [...props.modelValue, seat])
  }
}

// 获取座位标签（用于title属性）
const getSeatLabel = (seat) => {
  return `${String.fromCharCode(64 + seat.row)}排${seat.col}座`
}
</script>

<style scoped>
.seat-chart-brutalist {
  padding: var(--space-lg);
  background: var(--color-surface);
  border: var(--border-thick);
}

/* Screen */
.screen-container {
  margin-bottom: 30px;
  text-align: center;
}

.screen-label {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 3px;
  color: var(--color-text-dim);
  margin-bottom: 8px;
}

.screen-line {
  height: 2px;
  background: linear-gradient(90deg,
    transparent 0%,
    var(--color-accent) 20%,
    var(--color-accent) 80%,
    transparent 100%
  );
  position: relative;
}

.screen-line::after {
  content: '';
  position: absolute;
  bottom: -15px;
  left: 50%;
  transform: translateX(-50%);
  border-left: 15px solid transparent;
  border-right: 15px solid transparent;
  border-top: 12px solid var(--color-accent);
  opacity: 0.3;
}

/* Seats Container */
.seats-container {
  max-width: 700px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 40px repeat(var(--cols), 1fr);
  gap: 6px;
}

/* 列号 - 顶部 */
.column-labels {
  display: contents;
}

.column-spacer {
  /* 空占位符，与行号对齐 */
  grid-column: 1;
}

.column-number {
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: bold;
  color: var(--color-text-dim);
  text-align: center;
  padding: 4px 0;
}

/* 座位行 - 使用 grid 子元素 */
.seat-row {
  display: contents;
}

/* 行号 - 左侧 */
.row-number {
  grid-column: 1;
  height: 40px;
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: bold;
  color: var(--color-accent);
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 座位 */
.seat {
  height: 40px;
  border: 2px solid var(--color-border);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
  user-select: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-family: var(--font-mono);
}

/* 可选座位 */
.seat-available {
  background: var(--color-bg);
  color: var(--color-text-dim);
}

.seat-available:hover {
  background: var(--color-surface);
  border-color: var(--color-accent);
  transform: scale(1.15);
  box-shadow: 0 0 12px var(--color-accent);
  z-index: 10;
}

/* 已选座位 */
.seat-selected {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #000;
  font-weight: bold;
  box-shadow: 0 0 15px var(--color-accent);
  animation: seatSelect 0.3s ease;
}

@keyframes seatSelect {
  0% { transform: scale(0.9); }
  50% { transform: scale(1.15); }
  100% { transform: scale(1); }
}

/* 已售座位 */
.seat-sold {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  cursor: not-allowed;
  opacity: 0.6;
}

/* Legend */
.legend {
  display: flex;
  justify-content: center;
  gap: 35px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: var(--border-thick);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.legend-seat {
  width: 30px;
  height: 30px;
  border: 2px solid var(--color-border);
}

.legend-seat.available {
  background: var(--color-bg);
}

.legend-seat.selected {
  background: var(--color-accent);
  border-color: var(--color-accent);
}

.legend-seat.sold {
  background: var(--color-accent2);
  border-color: var(--color-accent2);
  opacity: 0.6;
}

.legend-text {
  font-family: var(--font-mono);
  font-size: 12px;
  letter-spacing: 2px;
  color: var(--color-text-dim);
  text-transform: uppercase;
}

/* Responsive */
@media (max-width: 768px) {
  .seats-container {
    grid-template-columns: 32px repeat(var(--cols), 1fr);
    gap: 4px;
  }

  .column-number {
    font-size: 10px;
    padding: 2px 0;
  }

  .row-number {
    height: 32px;
    font-size: 14px;
  }

  .seat {
    height: 32px;
    font-size: 9px;
  }

  .legend {
    gap: 20px;
  }

  .legend-seat {
    width: 24px;
    height: 24px;
  }

  .legend-text {
    font-size: 10px;
  }
}
</style>
