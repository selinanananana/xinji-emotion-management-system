<template>
  <div class="app-container">
    <!-- 顶部 Banner -->
    <div class="diary-header-banner">
      <div class="banner-content">
        <h2>我的日记</h2>
        <p class="tip-text">记录你的每一天心情，快速查询与管理日记</p>
      </div>
    </div>
    <!-- 搜索卡片 -->
    <el-card class="search-card mb24"> <!-- mb24 改大一点 -->
      <el-form
        :model="queryParams"
        ref="queryForm"
        size="small"
        :inline="true"
        class="search-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="queryParams.title"
            clearable
            @keyup.enter.native="handleQuery"
            size="mini"
            style="width:90px"
          />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
            v-model="queryParams.content"
            clearable
            @keyup.enter.native="handleQuery"
            size="mini"
            style="width:90px"
          />
        </el-form-item>

        <el-form-item label="情绪" prop="sentiment">
          <el-select
            v-model="queryParams.sentiment"
            placeholder="请选择"
            clearable
            size="mini"
            style="width:90px"
            @change="handleQuery"
          >
            <el-option label="悲伤" value="悲伤"></el-option>
            <el-option label="厌倦" value="厌倦"></el-option>
            <el-option label="焦虑" value="焦虑"></el-option>
            <el-option label="愤怒" value="愤怒"></el-option>
            <el-option label="惊喜" value="惊喜"></el-option>
            <el-option label="积极" value="积极"></el-option>
            <el-option label="低落" value="低落"></el-option>
            <el-option label="中性" value="中性"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="标签" prop="tagId">
          <el-select
            v-model="queryParams.tagId"
            placeholder="请选择标签"
            clearable
            size="mini"
            style="width:90px"
            @change="handleQuery"
          >
            <el-option
              v-for="item in tagOptions"
              :key="item.tagId"
              :label="item.tagName"
              :value="item.tagId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="更新时间" prop="dateRange">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            clearable
            size="mini"
            style="width:180px"
            @change="handleQuery"
          />
        </el-form-item>

        <el-form-item class="search-btns">
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 操作按钮 -->
      <el-row :gutter="10" class="mb24"> <!-- mb24 拉大间距 -->
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="el-icon-plus"
            size="mini"
            @click="handleAdd"
            v-hasPermi="['mood_diary:diary:add']"
          >新增</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="el-icon-download"
            size="mini"
            @click="handleExport"
            v-hasPermi="['mood_diary:diary:export']"
          >导出</el-button>
        </el-col>
      </el-row>
    </el-card>



    <!-- 瀑布流卡片列表 -->
    <div class="masonry" v-loading="loading">
      <div class="masonry-item" v-for="diary in diaryList" :key="diary.id">
        <el-card shadow="hover" class="diary-card">

          <!-- 标题 + 情绪标签 -->
          <div class="card-header">
            <span class="title">{{ diary.title }}</span>
            <el-tag
              v-if="diary.sentiment"
              :type="getMoodType(diary.sentiment)"
              size="small"
              class="sentiment-tag"
            >
              {{ diary.sentiment }}
            </el-tag>
          </div>

          <!-- 图片 -->
          <el-image
            v-if="diary.images"
            :src="getImageUrl(diary.images)"
            style="width:100%;border-radius:10px;margin-bottom:10px"
          />

          <!-- 内容摘要 -->
          <p class="content">{{ diary.content.replace(/<[^>]+>/g, '').slice(0,120) }}...</p>

          <!-- 标签 -->
          <div class="card-tags" v-if="diary.tags">
            <el-tag
              v-for="tagName in getTagNames(diary.tags)"
              :key="tagName"
              type="info"
              size="mini"
            >
              {{ tagName }}
            </el-tag>
          </div>

          <!-- AI 回复 & 评分 -->
          <div class="extras" v-if="diary.aiReply || diary.score">
            <div v-if="diary.aiReply" class="ai-reply">💡 {{ diary.aiReply }}</div>
          </div>

          <div class="meta-info">
            <div class="score" v-if="diary.score">⭐ {{ diary.score }}</div>
            <div class="time">🕒 {{ diary.updateTime }}</div>
          </div>

          <!-- 操作按钮 -->
          <div class="card-footer">
            <el-button type="text" size="mini" @click="handleUpdate(diary)" v-hasPermi="['mood_diary:diary:edit']">修改</el-button>
            <el-button type="text" size="mini" @click="handleDelete(diary)" v-hasPermi="['mood_diary:diary:remove']">删除</el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 分页 -->
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
      class="mt16"
    />

    <!-- 添加 / 修改日记对话框 -->
    <el-dialog
      :visible.sync="open"
      width="720px"
      top="8vh"
      append-to-body
      class="diary-dialog"
    >

      <!-- 自定义标题区 -->
      <div class="dialog-header">
        <div class="dialog-title">
          {{ title }}
        </div>
        <div class="dialog-subtitle">
          记录你的真实想法，让情绪被温柔对待
        </div>
      </div>

      <!-- 表单内容 -->
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-position="top"
        class="diary-form"
      >
        <el-form-item label="日记标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入本篇日记的标题"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="日记内容">
          <editor
            v-model="form.content"
            :min-height="260"
          />
        </el-form-item>

        <el-form-item label="心情图片">
          <image-upload v-model="form.images" />
        </el-form-item>

        <el-form-item label="情绪标签" prop="tags">
          <el-select
            v-model="form.tags"
            multiple
            clearable
            placeholder="请选择情绪标签"
            style="width: 100%;"
          >
            <el-option
              v-for="item in tagOptions"
              :key="item.tagId"
              :label="item.tagName"
              :value="item.tagId"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <!-- 底部按钮 -->
      <div slot="footer" class="dialog-footer">
        <el-button size="medium" @click="cancel">
          取 消
        </el-button>
        <el-button
          type="primary"
          size="medium"
          @click="submitForm"
        >
          保 存 日 记
        </el-button>
      </div>
    </el-dialog>


  </div>
</template>

<script>
import { listDiary, getDiary, delDiary, addDiary, updateDiary } from "@/api/mood_diary/diary"
import { listTag } from "@/api/tag/tag"

export default {
  name: "Diary",
  data() {
    return {
      loading: true,
      diaryList: [],
      total: 0,
      showSearch: true,
      open: false,
      title: "",
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        title: null,
        sentiment: null,
        tagId: null,
        dateRange: []
      },
      tagOptions: [],
      tagMap: {},
      form: { tags: [] },
      rules: { title: [{ required: true, message: "标题不能为空", trigger: "blur" }] }
    }
  },
  created() {
    this.getList()
    this.getTagList()
  },
  methods: {
    getMoodType(sentiment) {
      switch(sentiment) {
        case '积极': return 'success'
        case '消极': return 'danger'
        case '中性': return 'info'
        default: return 'warning'
      }
    },
    getList() {
      this.loading = true;
      const params = { ...this.queryParams };
      if (params.dateRange && params.dateRange.length === 2) {
        params.startUpdateTime = params.dateRange[0];
        params.endUpdateTime = params.dateRange[1];
      }
      listDiary(params).then(res => {
        this.diaryList = res.rows;
        this.total = res.total;
        this.loading = false;
      });
    },
    getTagList() {
      listTag().then(res => {
        this.tagOptions = res.rows;
        this.tagMap = {};
        res.rows.forEach(item => { this.tagMap[item.tagId] = item.tagName });
      });
    },
    getTagNames(tagString) {
      if (!tagString) return [];
      return tagString.split(",").map(tagId => this.tagMap[tagId] || tagId);
    },
    handleAdd() { this.open = true; this.title = "添加日记"; this.form = {} },
    handleUpdate(row) {
      this.open = true;
      this.title = "修改日记";
      this.form = { ...row };
      if (this.form.tags) this.form.tags = this.form.tags.split(",");
    },
    handleExport() {
      this.download('mood_diary/diary/export', { ...this.queryParams }, `diary_${Date.now()}.xlsx`)
    },
    handleDelete(row) { delDiary(row.id).then(() => this.getList()) },
    submitForm() {
      const payload = { ...this.form };
      if (Array.isArray(payload.tags)) payload.tags = payload.tags.join(",");
      if (payload.id) updateDiary(payload).then(() => this.getList())
      else addDiary(payload).then(() => this.getList())
      this.open = false;
    },
    getImageUrl(path) {
      if (!path) return null;
      return process.env.VUE_APP_BASE_API + path;
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() {
      this.queryParams = { pageNum: 1, pageSize: 10, userId: null, title: null, sentiment: null, dateRange: [] }
      this.getList();
    }
  }
}
</script>

<style scoped>
.app-container { padding: 20px; background: #f7f9ff; min-height: 100vh; }
/* 我的日记 Banner 样式 */
.diary-header-banner {
  background: linear-gradient(135deg, #4b8bff 0%, #6ecbff 100%);
  border-radius: 18px;
  padding: 30px 40px;
  color: white;
  margin-bottom: 20px;
}

.diary-header-banner .banner-content h2 {
  font-size: 28px;
  font-weight: 700;
}

.diary-header-banner .banner-content .tip-text {
  margin-top:6px;
  font-size:16px;
  opacity:.9;
}

/* 搜索卡片 */
.search-card {
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  padding: 16px;
  margin-bottom: 16px;
  background: #fff;
}

/* 搜索表单 */
.search-form { display:flex; flex-wrap:wrap; align-items:center; gap:10px; }
.search-form .el-form-item { margin-bottom: 6px; }

/* 瀑布流布局 */
.masonry { column-count: 4; column-gap: 20px; }
.masonry-item { break-inside: avoid; margin-bottom: 20px; }

/* 日记卡片 */
.diary-card {
  border-radius: 12px;
  padding: 12px;
  transition: transform 0.25s, box-shadow 0.25s;
}
.diary-card:hover, .search-card:hover { transform: translateY(-4px); box-shadow: 0 12px 24px rgba(0,0,0,0.12); }

/* 卡片内容 */
.card-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:8px; }
.title { font-size:16px; font-weight:600; color:#333; }
.sentiment-tag { margin-top:-4px; margin-bottom:6px; }

.content { font-size:13px; color:#444; margin:6px 0 10px; line-height:1.4; }
.card-tags { display:flex; flex-wrap:wrap; gap:4px; margin-bottom:6px; }
.extras { font-size:12px; color:#666; margin-bottom:8px; }
.ai-reply { color:#409EFF; font-style:italic; }
.meta-info { display:flex; justify-content:space-between; margin-top:6px; font-size:12px; color:#999; }

.card-footer { display:flex; justify-content:flex-end; border-top:1px solid #eee; padding-top:6px; }

.search-card .search-form { margin-bottom: 16px; } /* 表单和按钮行间距 */
/* ===== 日记弹窗整体 ===== */
.diary-dialog ::v-deep .el-dialog {
  border-radius: 20px;
  box-shadow: 0 20px 45px rgba(0, 0, 0, 0.18);
  overflow: hidden;
}

/* ===== 标题区 ===== */
.dialog-header {
  padding: 22px 28px 14px;
  border-bottom: 1px solid #f0f2f5;
  background: linear-gradient(135deg, #f8faff, #ffffff);
}

.dialog-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

.dialog-subtitle {
  margin-top: 6px;
  font-size: 14px;
  color: #909399;
}

/* ===== 表单区 ===== */
.diary-form {
  padding: 22px 28px;
}

.diary-form .el-form-item {
  margin-bottom: 22px;
}

/* 输入框统一圆角 */
.diary-form ::v-deep .el-input__inner,
.diary-form ::v-deep .el-textarea__inner {
  border-radius: 8px;
}

/* ===== 底部操作区 ===== */
.dialog-footer {
  padding: 16px 28px;
  border-top: 1px solid #f0f2f5;
  display: flex;
  justify-content: center;
  gap: 18px;
  background: #fafafa;
}

/* 主按钮更“官方” */
.dialog-footer .el-button--primary {
  padding: 10px 28px;
  font-size: 14px;
}


</style>
