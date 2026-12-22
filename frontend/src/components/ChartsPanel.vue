<template>
  <el-row :gutter="16">
    <el-col :xs="24" :md="12" :lg="8">
      <el-card shadow="never" class="chart-card">
        <template #header><span>Completion rate</span></template>
        <div ref="gaugeRef" class="chart"></div>
      </el-card>
    </el-col>
    <el-col :xs="24" :md="12" :lg="8">
      <el-card shadow="never" class="chart-card">
        <template #header><span>Status distribution</span></template>
        <div ref="pieRef" class="chart"></div>
      </el-card>
    </el-col>
    <el-col :xs="24" :md="12" :lg="8">
      <el-card shadow="never" class="chart-card">
        <template #header><span>Workload per member</span></template>
        <div ref="barRef" class="chart"></div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from "vue"
import * as echarts from "echarts"
import { getProjectStats } from "@/services/stats"

const props = defineProps({
  projectId: { type: [String, Number], required: true }
})

const gaugeRef = ref(null)
const pieRef = ref(null)
const barRef = ref(null)
const charts = []

async function load() {
  const stats = await getProjectStats(props.projectId)
  const colors = { TODO: "#909399", IN_PROGRESS: "#e6a23c", COMPLETED: "#67c23a" }

  const gauge = echarts.init(gaugeRef.value)
  gauge.setOption({
    series: [{
      type: "gauge",
      radius: "90%",
      center: ["50%", "55%"],
      startAngle: 210,
      endAngle: -30,
      min: 0,
      max: 100,
      progress: { show: true, width: 10 },
      axisLine: { lineStyle: { width: 10 } },
      axisTick: { show: false },
      splitLine: { length: 8, lineStyle: { width: 1 } },
      axisLabel: { distance: 16, fontSize: 10 },
      pointer: { show: false },
      detail: {
        formatter: "{value}%",
        fontSize: 18,
        offsetCenter: [0, "70%"],
        color: "#303133"
      },
      data: [{ value: stats.completionRate }]
    }]
  })
  charts.push(gauge)

  const pie = echarts.init(pieRef.value)
  pie.setOption({
    tooltip: { trigger: "item", confine: true },
    legend: { bottom: 0, left: "center", textStyle: { fontSize: 12 } },
    series: [{
      type: "pie",
      radius: ["40%", "65%"],
      center: ["50%", "42%"],
      avoidLabelOverlap: true,
      label: { show: false },
      data: [
        { name: "To Do", value: stats.statusCounts.TODO || 0, itemStyle: { color: colors.TODO } },
        { name: "In Progress", value: stats.statusCounts.IN_PROGRESS || 0, itemStyle: { color: colors.IN_PROGRESS } },
        { name: "Completed", value: stats.statusCounts.COMPLETED || 0, itemStyle: { color: colors.COMPLETED } }
      ]
    }]
  })
  charts.push(pie)

  const bar = echarts.init(barRef.value)
  bar.setOption({
    tooltip: { trigger: "axis", confine: true, appendToBody: true },
    legend: { bottom: 0 },
    grid: { left: 8, right: 8, top: 24, bottom: 34, containLabel: true },
    xAxis: {
      type: "category",
      data: stats.workload.map((w) => w.userName),
      axisLabel: { interval: 0, rotate: 30, fontSize: 11 }
    },
    yAxis: { type: "value", minInterval: 1 },
    series: [
      { name: "Total", type: "bar", barMaxWidth: 28, data: stats.workload.map((w) => w.totalTasks) },
      { name: "Completed", type: "bar", barMaxWidth: 28, data: stats.workload.map((w) => w.completedTasks) }
    ]
  })
  charts.push(bar)
}

function resize() {
  charts.forEach((chart) => chart.resize())
}

onMounted(async () => {
  await load()
  window.addEventListener("resize", resize)
})

onBeforeUnmount(() => {
  window.removeEventListener("resize", resize)
  charts.forEach((chart) => chart.dispose())
})
</script>

<style scoped>
.chart { height: 280px; }
.chart-card { margin-bottom: 16px; }
</style>
