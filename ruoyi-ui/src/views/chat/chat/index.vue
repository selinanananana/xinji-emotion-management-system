<template>
  <div class="chat-container">
    <!-- 人格选择 -->
    <el-card class="persona-card">
      <span class="label">陪伴人格：</span>
      <el-radio-group v-model="persona" size="small">
        <el-radio-button label="gentle">🌱 温柔型</el-radio-button>
        <el-radio-button label="rational">🧠 理性型</el-radio-button>
        <el-radio-button label="friend">🙂 朋友型</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 聊天区域（⚠️ 不用 el-card） -->
    <div class="chat-card">
      <div class="chat-list" ref="chatList" @scroll="onScroll">
        <div
          v-for="(item, index) in chatList"
          :key="index"
          :class="['chat-item', item.role]"
        >
          <div class="bubble">
            {{ item.content }}
          </div>
        </div>

        <!-- loading -->
        <div v-if="loading" class="chat-item ai">
          <div class="bubble loading">
            正在思考中<span class="dot-typing"></span>
          </div>
        </div>

      </div>
    </div>

    <!-- 输入区 -->
    <el-card class="input-card">
      <el-input
        type="textarea"
        v-model="message"
        :rows="3"
        placeholder="把你现在的感受说出来吧..."
        @keyup.enter.native="send"
      />
      <div class="send-btn">
        <el-button type="primary" :loading="loading" @click="send">
          发送
        </el-button>
      </div>
    </el-card>
  </div>
</template>
<script>
import request from '@/utils/request'

export default {
  name: 'EmotionChat',
  data() {
    return {
      persona: 'gentle',
      message: '',
      loading: false,

      chatList: [],

      pageNum: 1,
      pageSize: 2, // 一轮 user + assistant
      hasMore: true,
      loadingHistory: false
    }
  },

  mounted() {
    this.resetAndLoad()
  },

  methods: {
    /** ======================
     * 初始化 & 重置
     ====================== */
    resetAndLoad() {
      this.pageNum = 1
      this.hasMore = true
      this.chatList = []
      this.$nextTick(() => {
        this.loadHistory(true)
      })
    },

    /** ======================
     * 加载历史
     ====================== */
    loadHistory(isInit = false) {
      if (this.loadingHistory || !this.hasMore) return
      this.loadingHistory = true

      const el = this.$refs.chatList
      const oldScrollHeight = el ? el.scrollHeight : 0

      request({
        url: '/emotion/chat/history',
        method: 'get',
        params: {
          persona: this.persona,
          pageNum: this.pageNum,
          pageSize: this.pageSize
        }
      }).then(res => {
        const rows = res.rows || []

        const list = rows.map(item => ({
          role: item.memoryType === 'assistant' ? 'ai' : 'user',
          content: item.content
        }))

        // 后端 DESC → 前端 ASC
        const ordered = list.reverse()

        if (isInit) {
          this.chatList = ordered
          this.$nextTick(this.scrollBottom)
        } else {
          this.chatList = ordered.concat(this.chatList)
          this.$nextTick(() => {
            const newHeight = el.scrollHeight
            el.scrollTop = newHeight - oldScrollHeight
          })
        }

        if (rows.length < this.pageSize) {
          this.hasMore = false
        }

        this.pageNum++
      }).finally(() => {
        this.loadingHistory = false
      })
    },

    /** ======================
     * 上拉加载（关键）
     ====================== */
    onScroll() {
      const el = this.$refs.chatList
      if (!el || this.loadingHistory || !this.hasMore) return

      // ⭐ 关键：不要用 === 0
      if (el.scrollTop <= 20) {
        this.loadHistory()
      }
    },

    /** ======================
     * 发送消息
     ====================== */
    send() {
      if (!this.message.trim() || this.loading) return

      const text = this.message
      this.message = ''

      // 用户消息先入
      this.chatList.push({ role: 'user', content: text })
      this.scrollBottom()
      this.loading = true

      request({
        url: '/emotion/chat/talk',
        method: 'post',
        data: {
          persona: this.persona,
          message: text
        }
      }).then(res => {
        this.chatList.push({
          role: 'ai',
          content: res.data
        })
      }).finally(() => {
        this.loading = false
        this.scrollBottom()
      })
    },

    scrollBottom() {
      this.$nextTick(() => {
        const el = this.$refs.chatList
        if (el) el.scrollTop = el.scrollHeight
      })
    }
  }
}
</script>




<style scoped>
.chat-container {
  padding: 20px;
  background: #f7f9ff;
  min-height: 100vh;
}


.persona-card {
  margin-bottom: 16px;
  border-radius: 18px;
  background: #ffffff;
}


.label {
  margin-right: 10px;
  font-weight: bold;
}

.chat-card {
  height: 520px;
  border-radius: 18px;
  background: #ffffff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
}


.chat-list {
  height: 380px;
  overflow-y: auto;
  padding: 10px;
}

.chat-item {
  display: flex;
  margin-bottom: 10px;
}

.chat-item.user {
  justify-content: flex-end;
}

.chat-item.ai {
  justify-content: flex-start;
}

.bubble {
  max-width: 65%;
  padding: 10px 14px;
  border-radius: 10px;
  line-height: 1.6;
  font-size: 14px;
}

.chat-item.user .bubble {
  background-color: #409eff;
  color: #fff;
  border-bottom-right-radius: 2px;
}
.chat-item.ai .bubble.loading {
  background: linear-gradient(135deg, #f2f3f5, #f7f8fa);
  color: #909399;
  font-style: italic;
}

.chat-item.ai .bubble {
  background-color: #f2f3f5;
  color: #333;
  border-bottom-left-radius: 2px;
}

.loading {
  color: #999;
  font-style: italic;
}
.input-card {
  margin-top: 16px;
  border-radius: 18px;
  background: #ffffff;
}

.send-btn {
  text-align: right;
  margin-top: 8px;
}
/* AI 思考中动画 */
.dot-typing::after {
  content: '';
  animation: dots 1.4s infinite steps(4);
}

@keyframes dots {
  0% {
    content: '';
  }
  25% {
    content: '.';
  }
  50% {
    content: '..';
  }
  75% {
    content: '...';
  }
  100% {
    content: '';
  }
}

</style>
