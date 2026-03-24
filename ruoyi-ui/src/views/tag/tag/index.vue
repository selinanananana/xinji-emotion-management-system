<template>
  <div class="tag-container">

    <!-- 顶部 Banner -->
    <div class="tag-header-banner">
      <h2>标签管理</h2>
      <p class="tip-text">管理你的日记标签，快速查询与统计</p>
    </div>

    <!-- 搜索与操作卡片 -->
    <el-card class="control-card mb16">
      <el-form
        :model="queryParams"
        ref="queryForm"
        size="small"
        :inline="true"
        v-show="showSearch"
        label-width="68px"
      >
        <el-form-item label="标签名" prop="tagName">
          <el-input
            v-model="queryParams.tagName"
            placeholder="请输入标签名"
            clearable
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="10" class="mt12">
        <el-col :span="1.5">
          <el-button
            type="primary"
            plain
            icon="el-icon-plus"
            size="mini"
            @click="handleAdd"
            v-hasPermi="['tag:tag:add']"
          >新增</el-button>
        </el-col>
        <el-col :span="4">
          <el-button
            type="warning"
            plain
            icon="el-icon-download"
            size="mini"
            @click="handleExport"
            v-hasPermi="['tag:tag:export']"
          >导出</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 标签云 + 标签列表左右分布 -->
    <div class="tag-row">
      <!-- 标签云 -->
      <el-card class="tag-cloud-card">
        <h3 class="card-title">🔥 标签云</h3>
        <div class="tag-cloud">
          <span
            v-for="item in tagCloud"
            :key="item.tagName"
            class="tag-item"
            :style="{
              fontSize: (14 + item.count * 2) + 'px',
              color: item.color,
              transform: `rotate(${item.rotate}deg)`,
              left: item.left + 'px',
              top: item.top + 'px'
            }"
            @click="handleTagClick(item.tagName)"
          >
            {{ item.tagName }} ({{ item.count }})
          </span>
        </div>
      </el-card>

      <!-- 标签列表 -->
      <el-card class="table-card">
        <el-table
          v-loading="loading"
          :data="tagList"
          @selection-change="handleSelectionChange"
          stripe
          border
          style="width:100%"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="标签ID" prop="tagId" align="center" />
          <el-table-column label="标签名" prop="tagName" align="center" />
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['tag:tag:edit']"
              >修改</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                @click="handleDelete(scope.row)"
                v-hasPermi="['tag:tag:remove']"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div v-if="total > 0" class="pagination-wrapper">
          <pagination
            :total="total"
            :page.sync="queryParams.pageNum"
            :limit.sync="queryParams.pageSize"
            @pagination="getList"
          />
        </div>
      </el-card>
    </div>

    <!-- 添加/修改弹窗 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标签名" prop="tagName">
          <el-input v-model="form.tagName" placeholder="请输入标签名" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listTag, getTag, delTag, addTag, updateTag } from "@/api/tag/tag";
import { tagCount } from "@/api/mood_diary/diary";

export default {
  name: "Tag",
  data() {
    return {
      tagCloud: [],
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      tagList: [],
      title: "",
      open: false,
      queryParams: { pageNum: 1, pageSize: 10, tagName: null },
      form: {},
      rules: { tagName: [{ required: true, message: "标签名不能为空", trigger: "blur" }] }
    };
  },
  created() {
    this.getTagCloud();
    this.getList();
  },
  methods: {
    getTagCloud() {
      tagCount().then(res => {
        const containerWidth = 400;
        const containerHeight = 400;
        const centerX = containerWidth / 2;
        const centerY = containerHeight / 2;
        const maxRadius = Math.min(centerX, centerY) - 30;

        this.tagCloud = res.data.map(item => {
          const radius = Math.random() * maxRadius * 0.7;
          const angle = Math.random() * 2 * Math.PI;
          const x = centerX + radius * Math.cos(angle);
          const y = centerY + radius * Math.sin(angle);
          return {
            ...item,
            color: this.randomColor(),
            rotate: Math.random() < 0.5 ? 0 : 90,
            left: x,
            top: y
          };
        });
      });
    },
    randomColor() {
      const colors = ["#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399", "#9B59B6", "#3498DB", "#E74C3C"];
      return colors[Math.floor(Math.random() * colors.length)];
    },
    handleTagClick(tagName) {
      this.queryParams.tagName = tagName;
      this.handleQuery();
    },
    getList() {
      this.loading = true;
      listTag(this.queryParams).then(res => {
        this.tagList = res.rows;
        this.total = res.total;
        this.loading = false;
      });
    },
    cancel() {
      this.open = false;
      this.reset();
    },
    reset() {
      this.form = { tagId: null, tagName: null };
      if (this.$refs.form) this.$refs.form.resetFields();
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    resetQuery() {
      if (this.$refs.queryForm) this.$refs.queryForm.resetFields();
      this.handleQuery();
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.tagId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加标签";
    },
    handleUpdate(row) {
      this.reset();
      const tagId = row?.tagId || this.ids;
      getTag(tagId).then(res => {
        this.form = res.data;
        this.open = true;
        this.title = "修改标签";
      });
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.form.tagId != null) {
            updateTag(this.form).then(() => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addTag(this.form).then(() => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    handleDelete(row) {
      const tagIds = row?.tagId || this.ids;
      this.$modal.confirm(`是否确认删除标签编号为"${tagIds}"的数据？`).then(() => delTag(tagIds))
        .then(() => { this.getList(); this.$modal.msgSuccess("删除成功"); })
        .catch(() => {});
    },
    handleExport() {
      this.download('tag/tag/export', { ...this.queryParams }, `tag_${Date.now()}.xlsx`);
    }
  }
};
</script>

<style scoped>
.tag-container {
  padding: 20px;
  background: #f7f9ff;
  min-height: 100vh;
}

/* 顶部 Banner */
.tag-header-banner {
  background: linear-gradient(135deg, #4b8bff 0%, #6ecbff 100%);
  border-radius: 18px;
  padding: 30px 40px;
  color: white;
  margin-bottom: 20px;
}
.tag-header-banner h2 { font-size: 28px; font-weight: 700; }
.tag-header-banner .tip-text { margin-top:6px; font-size:16px; opacity:.9; }

/* 卡片统一风格 */
.control-card, .tag-cloud-card, .table-card {
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  padding: 20px;
  background: #fff;
  transition: transform 0.25s;
}
.control-card:hover, .tag-cloud-card:hover, .table-card:hover {
  transform: translateY(-4px);
}

.mb16 { margin-bottom: 16px; }
.mt12 { margin-top: 12px; }

/* 标签云 + 标签列表左右布局 */
.tag-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}
.tag-cloud-card, .table-card {
  flex: 1;
  min-width: 400px;
}

/* 标签云 */
.card-title { font-size: 20px; font-weight: 600; margin-bottom: 12px; color: #2c3e50; }
.tag-cloud { position: relative; width: 100%; height: 400px; }
.tag-item { position: absolute; cursor: pointer; transition: transform 0.3s ease, text-shadow 0.3s ease; }
.tag-item:hover { transform: scale(1.3) rotate(0deg); text-shadow: 0 4px 12px rgba(0,0,0,0.2); }

/* 表格卡片 */
.table-card .el-table { width: 100%; }
.pagination-wrapper { margin-top: 12px; text-align: right; }
</style>
