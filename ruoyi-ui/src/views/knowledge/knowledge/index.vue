<template>
  <div
    class="knowledge-page"
    :style="pageBackgroundStyle"
  >


  <!-- Banner -->
    <section class="banner">
      <h1 class="banner-title">情绪健康小知识</h1>
      <p class="banner-subtitle">
        认识情绪 · 接纳情绪 · 调节情绪
      </p>
    </section>

    <!-- 分类筛选 -->
    <section class="filter-bar">
      <div class="filter-inner">
        <div
          class="filter-btn"
          :class="{ active: currentCategory === '全部' }"
          :style="getAllBtnStyle(currentCategory === '全部')"
          @click="currentCategory = '全部'"
        >
          全部
        </div>


        <div
          v-for="cat in categoryList"
          :key="cat"
          class="filter-btn"
          :class="{ active: currentCategory === cat }"
          :style="getCategoryBtnStyle(cat, currentCategory === cat)"
          @click="currentCategory = cat"
        >
          {{ cat }}
        </div>
      </div>
    </section>

    <!-- 内容 -->
    <section class="content" v-loading="loading">
      <el-row>
        <el-col
          v-for="item in filteredList"
          :key="item.id"
          :span="24"
        >
          <article class="knowledge-item">
            <div class="item-icon">
              {{ item.icon || '🌿' }}
            </div>

            <div class="item-main">
              <h3 class="item-title">{{ item.title }}</h3>

              <!-- 分类标签 -->
              <span
                class="item-category"
                :style="getCategoryTagStyle(item.category)"
              >
                {{ item.category }}
              </span>

              <div class="item-content">
                <pre>{{ item.content }}</pre>
              </div>
            </div>
          </article>
        </el-col>
      </el-row>

      <el-empty
        v-if="!loading && filteredList.length === 0"
        description="暂无情绪科普内容"
      />
    </section>

  </div>
</template>


<script>
import { listKnowledge } from "@/api/knowledge/knowledge"

export default {
  name: "EmotionKnowledgeShow",
  data() {
    return {
      loading: true,
      knowledgeList: [],
      categoryList: [],
      currentCategory: "全部",

      // ⭐ 分类配色表（核心）
      categoryColorMap: {
        焦虑: "#F59E0B",
        压力: "#EF4444",
        放松: "#10B981",
        情绪调节: "#3B82F6",
        心理成长: "#8B5CF6"
      }
    }
  },
  created() {
    this.getList()
  },

  computed: {
    filteredList() {
      if (this.currentCategory === "全部") {
        return this.knowledgeList
      }
      return this.knowledgeList.filter(
        item => item.category === this.currentCategory
      )
    },

    // ⭐ 页面背景渐变
    pageBackgroundStyle() {
      if (this.currentCategory === "全部") {
        return {
          background:
            "linear-gradient(180deg, #f4f8ff 0%, #ffffff 60%)"
        }
      }

      const color =
        this.categoryColorMap[this.currentCategory] || "#409EFF"

      return {
        background: `
        linear-gradient(
          180deg,
          ${color}26 0%,
          ${color}12 30%,
          #ffffff 65%
        )
      `
      }
    }
  },

  methods: {
    getList() {
      this.loading = true
      listKnowledge({ pageNum: 1, pageSize: 100 }).then(res => {
        const rows = res.rows || []
        this.knowledgeList = rows.filter(item => item.status === "0")
        this.categoryList = [
          ...new Set(this.knowledgeList.map(item => item.category))
        ]
        this.loading = false
      })
    },
    getAllBtnStyle(active) {
      const color = "#409EFF"
      return active
        ? {
          background: color,
          color: "#fff"
        }
        : {
          color: color,
          border: `1px solid ${color}40`,
          background: `${color}15`
        }
    },

    // ⭐ 分类按钮样式
    getCategoryBtnStyle(category, active) {
      const color = this.categoryColorMap[category] || "#409EFF"
      return active
        ? {
          background: color,
          color: "#fff"
        }
        : {
          color: color,
          border: `1px solid ${color}40`,
          background: `${color}15`
        }
    },

    // ⭐ 内容区分类标签样式
    getCategoryTagStyle(category) {
      const color = this.categoryColorMap[category] || "#409EFF"
      return {
        color,
        background: `${color}1A`
      }
    }
  }
}
</script>


<style scoped>
/* 页面背景 */
.knowledge-page {
  min-height: 100vh;
  transition: background 0.6s ease;
}


/* Banner */
.banner {
  padding: 70px 20px 40px;
  text-align: center;
}

.banner-title {
  font-size: 36px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
}

.banner-subtitle {
  font-size: 16px;
  color: #6b7280;
}

/* 分类筛选 */
.filter-bar {
  margin-bottom: 36px;
}

.filter-inner {
  max-width: 900px;
  margin: 0 auto;
  display: flex;
  justify-content: center;
  gap: 14px;
  flex-wrap: wrap;
}

/* ⭐ 自定义筛选按钮 */
.filter-btn {
  min-width: 72px;
  height: 34px;
  padding: 0 18px;
  border-radius: 999px;

  display: flex;
  align-items: center;
  justify-content: center;

  font-size: 13px;
  font-weight: 500;
  cursor: pointer;

  border: 1px solid #e5e7eb;
  background: #ffffff;
  color: #374151;

  transition: all 0.25s ease;
}

.filter-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
}

.filter-btn.active {
  color: #fff;
  border: none;
}

/* 内容区域 */
.content {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 24px 80px;
}

/* 单条知识 */
.knowledge-item {
  display: flex;
  gap: 24px;
  padding: 28px 32px;
  margin-bottom: 24px;
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  transition: 0.3s ease;
}

.knowledge-item:hover {
  transform: translateY(-4px);
}

/* 图标 */
.item-icon {
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: #eef4ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

/* 主体内容 */
.item-main {
  flex: 1;
}

.item-title {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
}

/* 分类标签 */
.item-category {
  display: inline-block;
  margin-bottom: 16px;
  padding: 4px 14px;
  font-size: 12px;
  color: #2563eb;
  background: rgba(37, 99, 235, 0.1);
  border-radius: 999px;
}

/* 正文 */
.item-content {
  font-size: 15px;
  line-height: 1.9;
  color: #374151;
}

.item-content pre {
  margin: 0;
  white-space: pre-wrap;
  font-family: inherit;
}
</style>
