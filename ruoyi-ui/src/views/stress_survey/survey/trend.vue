<template>
  <div class="trend-container">
    <el-card>
      <h3 class="chart-title">💢 压力变化趋势</h3>

      <!-- 分类切换按钮 -->
      <div class="trend-tabs">
        <div
          v-for="item in trendOptions"
          :key="item.value"
          class="trend-tab"
          :class="{ active: type === item.value }"
          @click="switchType(item.value)"
        >
          {{ item.label }}
        </div>
      </div>

      <!-- 图表 -->
      <div ref="chart" class="chart"></div>
    </el-card>
  </div>
</template>

<script>
import * as echarts from "echarts";
import request from "@/utils/request";

export default {
  name: "StressTrend",
  props: {
    userId: { type: Number, default: 1 }
  },
  data() {
    return {
      type: "week",
      chart: null,
      trendOptions: [
        { label: "今天", value: "day" },
        { label: "近几天", value: "week" },
        { label: "近几月", value: "year" }
      ],
      xData: [],
      yData: []
    };
  },
  mounted() {
    this.chart = echarts.init(this.$refs.chart);
    this.loadTrend();
    window.addEventListener("resize", () => this.chart.resize()); // 自适应窗口大小
  },
  methods: {
    switchType(val) {
      this.type = val;
      this.loadTrend();
    },
    loadTrend() {
      request({
        url: "/stress_survey/survey/trend",
        method: "get",
        params: { userId: this.userId, type: this.type }
      }).then(res => {
        const rows = res.data || [];
        this.xData = rows.map(item => item.time);
        this.yData = rows.map(item => item.score);
        this.drawChart();
      });
    },
    drawChart() {
      this.chart.setOption({
        tooltip: { trigger: "axis" },
        xAxis: { type: "category", data: this.xData,  },
        yAxis: { type: "value" },
        series: [
          {
            name: "压力得分",
            type: "line",
            smooth: true,
            data: this.yData,
            areaStyle: { opacity: 0.4 }
          }
        ]
      });
    }
  }
};
</script>

<style scoped>
.trend-container {
  padding: 10px 0;
}

/* 卡片统一圆角，无阴影无边框，扩大宽度 */
.el-card {
  border-radius: 16px !important;
  box-shadow: none !important;
  border: none !important;
  //padding: 20px;
  //max-width: 2000px;      /* 放大卡片宽度 */
  margin: 0 auto 20px auto;
  background: #fff;
}

.chart-title {
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  color: #000;
  margin-bottom: 16px;
}

.trend-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.trend-tab {
  padding: 10px 22px;
  margin: 0 8px;
  border-radius: 24px;
  font-size: 15px;
  cursor: pointer;
  background: #f4f4f5;
  transition: all 0.25s;
}

.trend-tab:hover {
  background: #e0eaff;
  color: #409eff;
}

.trend-tab.active {
  background: #409eff;
  color: white;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

/* 图表容器加大 */
.chart {
  width: 100%;
  height: 500px; /* 加大图表高度 */
  border-radius: 16px;
}
</style>
