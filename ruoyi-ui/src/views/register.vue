<template>
  <div class="register-page">
    <!-- 背景流动光层 -->
    <div class="bg-glow"></div>

    <div class="register-card">
      <div class="logo-box">
        <img
          src="@/assets/logo/logo.png"
          alt="logo"
          class="logo-img"
        />
      </div>
      <h2 class="title">创建账号</h2>
      <p class="subtitle">加入心迹，让心灵被理解</p>

      <el-form ref="registerForm" :model="registerForm" :rules="registerRules" class="form-area">

        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="账号 / 手机号" prefix-icon="el-icon-user"/>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="registerForm.password" placeholder="请输入密码" type="password" prefix-icon="el-icon-lock"/>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" placeholder="确认密码" type="password" prefix-icon="el-icon-lock"/>
        </el-form-item>

        <el-form-item prop="code" v-if="captchaEnabled">
          <div class="captcha-box">
            <el-input v-model="registerForm.code" placeholder="验证码" prefix-icon="el-icon-picture"/>
            <img :src="codeUrl" class="captcha-img" @click="getCode"/>
          </div>
        </el-form-item>

        <div class="form-bottom">
          <router-link class="login-link" :to="'/login'">已有账号？去登录</router-link>
        </div>

        <el-button class="register-btn" type="primary" :loading="loading" @click="handleRegister">
          注册心迹
        </el-button>
      </el-form>
    </div>
  </div>
</template>


<script>
import { getCodeImg, register } from "@/api/login";

export default {
  name: "Register",
  data() {
    const equalToPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) callback(new Error("两次密码输入不一致"));
      else callback();
    };

    return {
      codeUrl: "",
      captchaEnabled: true,
      loading: false,
      registerForm: {
        username: "",
        password: "",
        confirmPassword: "",
        code: "",
        uuid: ""
      },
      registerRules: {
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
          { min: 2, max: 20, message: "账号长度必须 2-20 字符", trigger: "blur" }
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 5, max: 20, message: "密码长度必须 5-20 字符", trigger: "blur" },
          { pattern: /^[^<>"'|\\]+$/, message: "不能包含非法字符 < > \" ' \\ |", trigger: "blur" }
        ],
        confirmPassword: [
          { required: true, message: "请再次输入密码", trigger: "blur" },
          {
            validator: (rule, value, callback) => {
              if (value !== this.registerForm.password) {
                callback(new Error("两次密码输入不一致"));
              } else {
                callback();
              }
            }, trigger: "blur"
          }
        ],
        code: [{ required: true, message: "请输入验证码", trigger: "change" }]
      }

    };
  },
  created() {
    this.getCode();
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled ?? true;
        this.codeUrl = "data:image/gif;base64," + res.img;
        this.registerForm.uuid = res.uuid;
      });
    },
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (!valid) return;

        this.loading = true;

        register(this.registerForm)
          .then(() => {
            this.$alert(`<font color='green'>账号 ${this.registerForm.username} 注册成功！</font>`,
              "系统提示", { dangerouslyUseHTMLString: true })
              .then(() => this.$router.push("/login"));
          })
          .catch(() => {
            this.loading = false;
            this.getCode();
          });
      });
    }

  }
};
</script>


<style scoped>
.logo-box {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.logo-box svg {
  display: block;
}
.logo-img {
  width: 150px;
  height: 150px;
  object-fit: contain;
}
/* 背景渐变 + 流动光影 */
.register-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: radial-gradient(circle at 20% 30%, #d7c5ff 0%, #9ccaff 45%, #6c6bff 100%);
  overflow: hidden;
}

.bg-glow {
  position: absolute;
  width: 700px;
  height: 700px;
  filter: blur(150px);
  background: linear-gradient(120deg, #ffc8ff, #a0c6ff, #e6b3ff);
  animation: float 6s infinite alternate ease-in-out;
}

@keyframes float {
  from { transform: translate(-80px, -60px); }
  to { transform: translate(80px, 80px); }
}

/* 中心玻璃面板 */
.register-card {
  width: 420px;
  padding: 40px 45px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(22px);
  box-shadow: 0 15px 50px rgba(0, 0, 0, .15);
  animation: fadeIn .8s ease forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 文本 */
.title {
  text-align: center;
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 8px;
  color: #fff;
}
.subtitle {
  text-align: center;
  color: #eee;
  margin-bottom: 28px;
}

/* 输入框 */
.el-input {
  --el-input-border: transparent;
  background: rgba(255,255,255,0.35);
  border-radius: 12px;
  height: 42px;
}
.el-input__inner { border-radius: 12px !important; }

/* 验证码 */
.captcha-box { display: flex; align-items: center; }
.captcha-img {
  height: 42px;
  border-radius: 12px;
  margin-left: 10px;
  cursor: pointer;
}

/* 底部 */
.form-bottom {
  display: flex;
  justify-content: flex-end;
  margin: 10px 0 20px;
}
.login-link { color: #fff; font-size: 14px; }

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 46px;
  border-radius: 28px;
  font-size: 17px;
  background: linear-gradient(135deg, #7c5dff, #c792ff);
  border: none;
  box-shadow: 0 6px 15px rgba(112, 84, 255, .4);
}
</style>
