<template>
  <div class="home-container">

    <!-- 顶部欢迎 Banner -->
    <div class="header-banner">
      <div class="banner-left">
        <h2>欢迎回来，{{ userName }} 同学</h2>
        <p class="tip-text">{{ warmTip }}</p>
      </div>
      <img class="banner-img" src="https://cdn.jsdelivr.net/gh/TravelFrog001/static/study-girl.svg" alt="">
    </div>

    <!-- 数据概览 -->
    <div class="stats-wrapper">
      <el-card class="stats-card" shadow="hover">
        <div class="icon-circle icon-blue"><i class="el-icon-edit-outline"/></div>
        <div class="stats-info">
          <div class="num">{{ todayCount }}</div>
          <div class="label">今日记录</div>
        </div>
      </el-card>

      <el-card class="stats-card" shadow="hover">
        <div class="icon-circle icon-green"><i class="el-icon-document"/></div>
        <div class="stats-info">
          <div class="num">{{ totalCount }}</div>
          <div class="label">总日记</div>
        </div>
      </el-card>

      <el-card class="stats-card" shadow="hover">
        <div class="icon-circle icon-yellow"><i class="el-icon-data-analysis"/></div>
        <div class="stats-info">
          <div class="num">{{ topSentiment }}</div>
          <div class="label">最近情绪</div>
        </div>
      </el-card>

      <el-card class="stats-card" shadow="hover">
        <div class="icon-circle icon-red"><i class="el-icon-s-opportunity"/></div>
        <div class="stats-info">
          <div class="num">{{ lastScore }}</div>
          <div class="label">{{ lastLevel }}</div>
        </div>
      </el-card>
    </div>
    <!-- ⭐ MBTI 人格测试模块 -->
    <el-card class="mbti-card" shadow="hover">
      <div class="mbti-content">
        <!-- 左侧 icon -->
        <div class="icon-circle icon-purple">
          <i class="el-icon-user-solid"></i>
        </div>

        <!-- 中间信息 -->
        <div class="mbti-info">
          <div class="mbti-title">🧠 MBTI 人格测试</div>
          <div class="mbti-desc">
            了解你的性格类型，探索更适合自己的学习与生活方式
          </div>
        </div>

        <!-- 右侧按钮 -->
        <el-button
          type="primary"
          class="mbti-btn"
          @click="gotoMbti"
        >
          开始测试
        </el-button>
      </div>
    </el-card>
    <!-- 😊 情绪日历 -->
    <el-card class="calendar-card" shadow="hover">
      <h3 class="chart-title">📅 情绪日历</h3>

      <el-calendar v-model="calendarDate">
        <template slot="dateCell" slot-scope="{ date, data }">
          <div class="calendar-cell" :class="'mood-' + getMoodLevel(data.day)">
          <div class="day">{{ data.day.split('-')[2] }}</div>
            <div class="emoji">
              {{ getMoodEmoji(data.day) }}
            </div>
          </div>
        </template>
      </el-calendar>
    </el-card>


    <!-- 图表双列布局 -->
    <div class="chart-grid">
      <!-- 情绪变化趋势 -->
      <el-card class="chart-card" shadow="hover">

        <div class="chart-header">
          <h3 class="chart-title">📈 情绪变化趋势</h3>
          <div class="trend-tabs">
            <div
              v-for="type in moodTrendOptions"
              :key="type.value"
              class="trend-tab"
              :class="{ active: trendType === type.value }"
              @click="changeTrend(type.value)"
            >
              {{ type.label }}
            </div>
          </div>
        </div>

          <div ref="lineChart" class="chart-box"></div>
      </el-card>


      <!-- 压力变化趋势 -->
      <el-card class="chart-card" shadow="hover">
        <h3 class="chart-title">💢 压力变化趋势</h3>
        <div ref="stressChart" class="chart-box"></div>
      </el-card>
    </div>


    <!-- 情绪类别占比 -->
    <el-card class="chart-card" shadow="hover" style="margin-top:20px;">
      <h3 class="chart-title">🎨 情绪类别占比</h3>
      <div ref="pieChart" class="chart-box"></div>
    </el-card>

  </div>
</template>

<script>
import * as echarts from "echarts";
import request from "@/utils/request";
import { listSurvey } from "@/api/stress_survey/survey";
import Trend from "@/views/stress_survey/survey/trend.vue";

export default {
  components: {
    Trend
  },
  watch: {
    calendarDate(val) {
      this.loadMoodCalendar();
    }
  },

  data() {
    return {
      userName: "心恬",
      warmTip: "",
      todayCount: 0,
      totalCount: 0,
      topSentiment: "",
      lastScore: "-",
      lastLevel: "-",
      lineChartInstance: null,
      pieChartInstance: null,
      stressChartInstance: null,
      moodData: [],
      stressData: [],
      userId: 100,
      trendType: "week",
      moodTrendOptions: [
        { label: "今天", value: "day" },
        { label: "近几天", value: "week" },
        { label: "近几月", value: "year" }
      ],
      moodCalendarMap: {}, // { '2025-12-03': 78 }
      calendarDate: new Date(),

    };
  },

  mounted() {
    this.showWarmTip();
    this.$nextTick(() => {
      this.initCharts();
      this.fetchHomeStats();
      this.fetchMoodTrend();
      this.fetchStressTrend();
      this.fetchDistribution();
      this.loadMoodCalendar();


    });
  },

  methods: {
    showWarmTip() {
      const tips = [
        "愿你眼里有光，心中有暖。",
        "每一次努力都在积蓄力量。",
        "向着目标前进的你，是最闪亮的星。",
        "任何风雨都无法阻挡你的脚步。"
      ];
      this.warmTip = tips[Math.floor(Math.random() * tips.length)];
    },

    initCharts() {
      this.lineChartInstance = echarts.init(this.$refs.lineChart);
      this.pieChartInstance = echarts.init(this.$refs.pieChart);
      this.stressChartInstance = echarts.init(this.$refs.stressChart);
    },

    async fetchHomeStats() {
      try {
        const res = await request.get("/mood_diary/diary/dashboard", { params: { userId: this.userId } });
        const d = res.data;
        this.todayCount = d.todayCount;
        this.totalCount = d.totalCount;
        this.topSentiment = d.topSentiment;
      } catch (err) {
        console.error("获取首页统计失败", err);
      }
      this.loadSurveyData(); // 加载最近压力数据
    },
    changeTrend(type) {
      this.trendType = type;
      this.fetchMoodTrend();
    },
    async fetchMoodTrend() {
      try {
        const res = await request.get("/mood_diary/diary/trend", {
          params: { userId: this.userId, type: this.trendType }
        });
        this.moodData = res.data || [];
        this.lineChartInstance.setOption({
          tooltip: { trigger: "axis" },
          xAxis: { type: "category", data: this.moodData.map(v => v.time) },
          yAxis: { type: "value" },
          series: [{ type: "line", smooth: true, data: this.moodData.map(v => v.score) }]
        });
      } catch (err) {
        console.error("获取情绪趋势失败", err);
      }
    },

    async fetchStressTrend() {
      try {
        const res = await getTrend({ userId: this.userId });
        this.stressData = res.data || [];

        if (this.stressData.length > 0) {
          const last = this.stressData[this.stressData.length - 1];
          this.lastScore = last.scoreTotal;
          this.lastLevel = last.scoreTotal < 20 ? "压力很低"
            : last.scoreTotal < 40 ? "中等压力" : "高压力";
        }

        this.stressChartInstance.setOption({
          tooltip: { trigger: "axis" },
          xAxis: { type: "category", data: this.stressData.map(v => v.time) },
          yAxis: { type: "value" },
          series: [{ type: "line", smooth: true, data: this.stressData.map(v => v.scoreTotal) }]
        });
      } catch (err) {
        console.error("获取压力趋势失败", err);
      }
    },
    async loadMoodCalendar() {
      const date = this.calendarDate;
      const year = date.getFullYear();
      const month = date.getMonth() + 1;

      const res = await request.get("/mood_diary/diary/calendar",
        { params: { userId: this.userId, year, month } }
      );

      // 转成 Map，方便按天取
      this.moodCalendarMap = {};
      res.data.forEach(item => {
        this.moodCalendarMap[item.day] = item.score;
      });
    },

    getMoodEmoji(day) {
      const score = this.moodCalendarMap[day];

      if (score === undefined) return "";
      if (score >= 0.6) return "😄";
      if (score >= 0.4) return "😐";
      return "😞";
    },
    getMoodLevel(day) {
      const score = this.moodCalendarMap[day];
      if (score >= 0.6) return 'good';
      if (score >= 0.4) return 'normal';
      if (score !== undefined) return 'bad';
      return '';
    },

// ⭐ 跳转到 16Personalities 网站
    gotoMbti() {
      window.open("https://www.16personalities.com/free-personality-test", "_blank");
    },

    async fetchDistribution() {
      try {
        const res = await request.get("/mood_diary/diary/distribution", { params: { userId: this.userId } });
        this.pieChartInstance.setOption({
          series: [{
            type: "pie",
            radius: "55%",
            data: res.data.map(v => ({ name: v.sentiment, value: v.count }))
          }]
        });
      } catch (err) {
        console.error("获取情绪分布失败", err);
      }
    },

    async loadSurveyData() {
      try {
        const res = await listSurvey({ userId: this.userId });
        const rows = res.rows.sort((a, b) => new Date(a.createTime) - new Date(b.createTime));
        if (rows.length > 0) {
          const last = rows[rows.length - 1];
          this.lastScore = last.scoreTotal;
          this.lastLevel = last.scoreTotal < 20 ? "压力很低"
            : last.scoreTotal < 40 ? "中等压力" : "高压力";
        }

        this.stressChartInstance.setOption({
          tooltip: { trigger: "axis" },
          xAxis: { type: "category", data: rows.map(v => v.createTime.substring(0, 10)) },
          yAxis: { type: "value" },
          series: [{ type: "line", smooth: true, data: rows.map(v => v.scoreTotal) }]
        });
      } catch (err) {
        console.error("加载压力测评数据失败", err);
      }
    },
  }
};
</script>

<style scoped>
.chart-header {
  display: flex;
  justify-content: space-between; /* 左右分开 */
  align-items: center;            /* 垂直居中对齐 */
  margin-bottom: 12px;
}

.chart-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.trend-tabs {
  display: flex;
  gap: 12px;
}

.trend-tab {
  padding: 6px 18px;
  border-radius: 20px;
  background-color: #f0f2f5;
  color: #606266;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.trend-tab.active {
  background: linear-gradient(135deg, #4b8bff 0%, #6ecbff 100%); /* 官方蓝色高亮 */
  color: white;
  box-shadow: 0 4px 12px rgba(64,158,255,0.3);
}

.trend-tab:hover {
  background-color: #d1e4ff;
  color: #409EFF;
  transform: translateY(-2px);
}

.chart-box {
  width: 100%;
  height: 360px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.home-container {
  padding: 20px;
  background: #f7f9ff;
  min-height: 100vh;
}

/* Banner */
.header-banner {
  background: linear-gradient(135deg, #4b8bff 0%, #6ecbff 100%);
  border-radius: 18px;
  padding: 34px 42px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.banner-left h2 { font-size: 32px; font-weight: 700; }
.banner-img { width: 160px; }
.tip-text { margin-top:6px; opacity:.9; font-size:16px }

/* Stats */
.stats-wrapper {
  margin-top: 20px;
  display: flex;
  gap: 18px;
}
.stats-card {
  flex: 1;
  display: flex;
  padding: 20px;
  gap: 14px;
  border-radius: 14px;
  align-items: center;
  transition: .25s;
}
.stats-card:hover { transform: translateY(-4px); }

.icon-circle {
  width:50px; height:50px; border-radius:50%;
  display:flex; justify-content:center; align-items:center;
  font-size:24px; color:white;
}
.icon-blue {
  background: linear-gradient(135deg, #4d79ff, #6ea0ff);
  box-shadow: 0 4px 12px rgba(77, 121, 255, 0.3);
  transition: all 0.25s;
}

.icon-green {
  background: linear-gradient(135deg, #2ecc71, #58d68d);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.3);
  transition: all 0.25s;
}

.icon-yellow {
  background: linear-gradient(135deg, #f1c40f, #f7d13d);
  box-shadow: 0 4px 12px rgba(241, 196, 15, 0.3);
  transition: all 0.25s;
}

.icon-red {
  background: linear-gradient(135deg, #ff6b6b, #ff8787);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
  transition: all 0.25s;
}

.num { font-size:28px; font-weight:700; }
.label { color:#666; font-size:14px }
/* MBTI 模块 */
.mbti-card {
  margin-top: 20px;
  border-radius: 16px;
  background: linear-gradient(135deg, #bfa8ff 0%, #e6ddff 100%);
  color: white;
  transition: all 0.25s;
}

.mbti-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(155, 140, 255, 0.35);
}

.mbti-content {
  display: flex;
  align-items: center;
  gap: 18px;
}

.icon-purple {
  background: linear-gradient(135deg, #6f5cff, #9b8cff);
  box-shadow: 0 4px 12px rgba(111, 92, 255, 0.35);
}

.mbti-info {
  flex: 1;
}

.mbti-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 6px;
}

.mbti-desc {
  font-size: 14px;
  opacity: 0.9;
}

.mbti-btn {
  background: white !important;
  color: #6f5cff !important;
  border: none;
  font-weight: 600;
  padding: 10px 22px;
  border-radius: 20px;
}

.mbti-btn:hover {
  background: #f3f1ff !important;
}
.calendar-card {
  margin-top: 28px;
  border-radius: 18px;
  padding: 16px 20px 10px;
  background: linear-gradient(180deg, #ffffff 0%, #f9fbff 100%);
}

.calendar-cell {
  height: 100%;
  width: 100%;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  transition: all 0.25s;
}


.calendar-cell:hover {
  border-color: #409EFF; /* Element 官方蓝 */
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
}


.calendar-cell .day {
  font-size: 13px;
  color: #8a8a8a;
}

.calendar-cell .emoji {
  font-size: 26px;
  margin-top: 6px;
}




::v-deep .el-calendar-table td {
  border-radius: 12px;
}

::v-deep .el-calendar-day {
  padding: 4px;
}


::v-deep .el-calendar-day:hover {
  background: #f0f6ff;
}
.calendar-cell.mood-good {
  background: linear-gradient(135deg, #e8f7ee, #f2fcf6);
  color: #2ecc71;
}

.calendar-cell.mood-normal {
  background: linear-gradient(135deg, #fff4e5, #fffaf2);
  color: #e6a23c;
}

.calendar-cell.mood-bad {
  background: linear-gradient(135deg, #fdecea, #fff5f5);
  color: #f56c6c;
}


/* charts */
.chart-grid {
  margin-top:20px;
  display:grid;
  grid-template-columns:1fr 1fr;
  gap:20px;
}

.chart-card {
  border-radius: 18px;
  padding: 16px 20px 10px;
  background: #ffffff;
}

.chart-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  transform: translateY(-2px);
  transition: all 0.25s;
}

.chart-title {
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 14px;
}

</style>
