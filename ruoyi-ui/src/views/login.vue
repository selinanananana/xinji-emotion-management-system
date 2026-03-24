<template>
  <div class="login-page">
    <!-- 背景流动光层 -->
    <div class="bg-glow"></div>

    <div class="login-card">
      <div class="logo-box">
        <img
          src="@/assets/logo/logo.png"
          alt="logo"
          class="logo-img"
        />
      </div>


      <h2 class="title">心迹 · 情感陪伴系统</h2>
      <p class="subtitle">让情绪被看见，让心灵被理解</p>

      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="form-area">

        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="账号 / 手机号" prefix-icon="el-icon-user"/>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="loginForm.password" placeholder="请输入密码" type="password"
                    prefix-icon="el-icon-lock"
                    @keyup.enter.native="handleLogin"/>
        </el-form-item>

        <el-form-item prop="code" v-if="captchaEnabled">
          <div class="captcha-box">
            <el-input v-model="loginForm.code" placeholder="验证码" prefix-icon="el-icon-picture"/>
            <img :src="codeUrl" class="captcha-img" @click="getCode"/>
          </div>
        </el-form-item>

        <div class="form-bottom">
          <el-checkbox v-model="loginForm.rememberMe">记住登录</el-checkbox>
          <router-link class="register-link" :to="'/register'">注册账号</router-link>
        </div>

        <el-button class="login-btn" type="primary" :loading="loading" @click="handleLogin">
          进入心迹
        </el-button>
      </el-form>

    </div>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";

export default {
  name: "Login",
  data() {
    return {
      codeUrl: "",
      captchaEnabled: true,
      loading: false,
      loginForm: { username: "", password: "", rememberMe: false, code: "", uuid: "" },
      loginRules: {
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }],
        code: [{ required: true, message: "请输入验证码", trigger: "change" }]
      }
    };
  },
  created() {
    this.getCode();
    this.getCookie();
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled ?? true;
        this.codeUrl = "data:image/gif;base64," + res.img;
        this.loginForm.uuid = res.uuid;
      });
    },
    getCookie() {
      this.loginForm.username = Cookies.get("username") || "";
      this.loginForm.password = Cookies.get("password") ? decrypt(Cookies.get("password")) : "";
      this.loginForm.rememberMe = Cookies.get("rememberMe") === "true";
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true;
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 });
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 });
            Cookies.set("rememberMe", true, { expires: 30 });
          }
          this.$store.dispatch("Login", this.loginForm)
            .then(() => this.$router.push("/"))
            .finally(() => (this.loading = false));
        }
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
.login-page {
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
.login-card {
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
.el-input__inner {
  border-radius: 12px !important;
}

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
  justify-content: space-between;
  margin: 10px 0 20px;
}
.register-link { color: #fff; }

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 46px;
  border-radius: 28px;
  font-size: 17px;
  background: linear-gradient(135deg, #7c5dff, #c792ff);
  border: none;
  box-shadow: 0 6px 15px rgba(112, 84, 255, .4);
}
</style>
