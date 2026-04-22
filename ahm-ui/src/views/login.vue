<template>
  <div class="login-page">

    <!-- ① 全页背景（SVG 完整铺满） -->
    <div class="login-bg"></div>

    <!-- ② 左侧品牌文字叠加层 -->
    <div class="login-brand">
      <div class="brand-logo">
        <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 18a12 12 0 1 1 24 0c0 7-4 10-6 13-1 2-1 4 1.5 4s4-3 3-6"
                stroke="#7dd3fc" stroke-width="2.2" stroke-linecap="round"/>
          <path d="M18 18c0-3.3 2.7-6 6-6s6 2.7 6 6c0 3-2 5-3 7"
                stroke="#38bdf8" stroke-width="2" stroke-linecap="round"/>
          <polyline points="28,26 31,21 34,28 37,18 40,23" fill="none"
                    stroke="#0cbfb3" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <circle cx="31" cy="21" r="1.5" fill="#7ef4ec"/>
          <circle cx="34" cy="28" r="1.5" fill="#7ef4ec"/>
          <circle cx="37" cy="18" r="1.5" fill="#7ef4ec"/>
        </svg>
      </div>
      <div class="brand-name">{{ title }}</div>
      <div class="brand-en">Auditory Health Monitor</div>
      <div class="brand-features">
        <div class="feat"><span class="dot dot-blue"></span>纯音测听数据管理</div>
        <div class="feat"><span class="dot dot-green"></span>噪声暴露风险评估</div>
        <div class="feat"><span class="dot dot-purple"></span>患者档案全周期追踪</div>
      </div>
    </div>

    <!-- ③ 右侧登录卡片（绝对定位，贴右） -->
    <div class="login-card-wrap">
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
        <div class="form-header">
          <h3 class="form-title">欢迎登录</h3>
          <p class="form-sub">请输入您的账号和密码</p>
        </div>
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" type="text" auto-complete="off" placeholder="账号">
            <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon"/>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" auto-complete="off"
                    placeholder="密码" @keyup.enter.native="handleLogin">
            <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon"/>
          </el-input>
        </el-form-item>
        <el-form-item prop="code" v-if="captchaEnabled">
          <el-input v-model="loginForm.code" auto-complete="off" placeholder="验证码"
                    style="width:63%" @keyup.enter.native="handleLogin">
            <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon"/>
          </el-input>
          <div class="login-code">
            <img :src="codeUrl" @click="getCode" class="login-code-img"/>
          </div>
        </el-form-item>
        <el-checkbox v-model="loginForm.rememberMe" style="margin:0 0 20px 0;">记住密码</el-checkbox>
        <el-form-item style="width:100%;">
          <el-button :loading="loading" size="medium" type="primary"
                     style="width:100%;height:46px;font-size:16px;letter-spacing:4px;"
                     @click.native.prevent="handleLogin">
            <span v-if="!loading">登 录</span>
            <span v-else>登 录 中...</span>
          </el-button>
          <div style="float:right;margin-top:10px;" v-if="register">
            <router-link class="link-type" :to="'/register'">立即注册</router-link>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <!-- ④ 底部版权 -->
    <div class="login-footer">{{ footerContent }}</div>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'
import defaultSettings from '@/settings'

export default {
  name: "Login",
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      footerContent: defaultSettings.footerContent,
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
        password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
        code:     [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      captchaEnabled: true,
      register: false,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler(route) { this.redirect = route.query && route.query.redirect },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username:   username   === undefined ? this.loginForm.username : username,
        password:   password   === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        this.loading = true
        if (this.loginForm.rememberMe) {
          Cookies.set("username",   this.loginForm.username, { expires: 30 })
          Cookies.set("password",   encrypt(this.loginForm.password), { expires: 30 })
          Cookies.set("rememberMe", this.loginForm.rememberMe, { expires: 30 })
        } else {
          Cookies.remove("username")
          Cookies.remove("password")
          Cookies.remove("rememberMe")
        }
        this.$store.dispatch("Login", this.loginForm).then(() => {
          this.$router.push({ path: this.redirect || "/" }).catch(() => {})
        }).catch(() => {
          this.loading = false
          if (this.captchaEnabled) this.getCode()
        })
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
/* ── 整页容器：相对定位，撑满视口 ── */
.login-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ── ① 背景图：绝对定位铺满全页 ── */
.login-bg {
  position: absolute;
  inset: 0;                          /* top/right/bottom/left = 0 */
  background-image: url("../assets/images/login-background.svg");
  background-size: cover;
  background-position: center center;
  background-repeat: no-repeat;
}

/* ── ② 左侧品牌叠加层 ── */
.login-brand {
  position: absolute;
  left: 7%;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  max-width: 340px;

  .brand-logo svg {
    width: 68px;
    height: 68px;
    filter: drop-shadow(0 0 14px rgba(56,189,248,0.55));
    margin-bottom: 16px;
  }
  .brand-name {
    font-size: 26px;
    font-weight: 700;
    color: #e0f2fe;
    letter-spacing: 2px;
    text-shadow: 0 0 24px rgba(56,189,248,0.5);
    margin-bottom: 6px;
  }
  .brand-en {
    font-size: 13px;
    color: #38bdf8;
    letter-spacing: 1px;
    opacity: 0.8;
    margin-bottom: 28px;
  }
  .brand-features {
    display: flex;
    flex-direction: column;
    gap: 12px;
    .feat {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 14px;
      color: #bae6fd;
      opacity: 0.85;
    }
  }
}
.dot {
  display: inline-block;
  width: 7px; height: 7px;
  border-radius: 50%;
  flex-shrink: 0;
}
.dot-blue   { background: #38bdf8; box-shadow: 0 0 7px #38bdf8; }
.dot-green  { background: #34d399; box-shadow: 0 0 7px #34d399; }
.dot-purple { background: #a78bfa; box-shadow: 0 0 7px #a78bfa; }

/* ── ③ 登录卡片：绝对定位，右侧垂直居中 ── */
.login-card-wrap {
  position: absolute;
  right: 6%;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
  width: 400px;
}

.login-form {
  width: 100%;
  padding: 48px 40px 36px;
  background: rgba(7, 30, 61, 0.75);
  border: 1px solid rgba(56, 189, 248, 0.2);
  border-radius: 18px;
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  box-shadow: 0 24px 64px rgba(0,0,0,0.5),
              0 0 0 1px rgba(56,189,248,0.08) inset;

  .el-input { height: 44px; input { height: 44px; } }
  .input-icon { height: 44px; width: 15px; margin-left: 2px; }

  ::v-deep .el-input__inner {
    background: rgba(255,255,255,0.07) !important;
    border-color: rgba(56,189,248,0.22) !important;
    color: #e0f2fe !important;
    height: 44px;
    line-height: 44px;
    border-radius: 8px;
    &::placeholder { color: #4a6080; }
    &:focus { border-color: rgba(56,189,248,0.55) !important;
              box-shadow: 0 0 0 2px rgba(56,189,248,0.1) !important; }
  }
  ::v-deep .el-input__prefix { color: #38bdf8; }
  ::v-deep .el-form-item__error { color: #f87171; }
  ::v-deep .el-checkbox__label { color: #94a3b8; font-size: 13px; }
  ::v-deep .el-checkbox__inner {
    background: transparent;
    border-color: rgba(56,189,248,0.4);
  }
  ::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
    background: #1d6fad;
    border-color: #38bdf8;
  }
  /* 登录按钮 */
  ::v-deep .el-button--primary {
    background: linear-gradient(135deg, #1d6fad 0%, #0cbfb3 100%);
    border: none;
    border-radius: 10px;
    font-weight: 600;
    letter-spacing: 4px;
    box-shadow: 0 4px 20px rgba(13,191,179,0.35);
    transition: all 0.3s;
    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 6px 28px rgba(13,191,179,0.5);
    }
  }
}

.form-header {
  text-align: center;
  margin-bottom: 30px;
}
.form-title {
  font-size: 24px;
  font-weight: 700;
  color: #e0f2fe;
  margin: 0 0 8px;
  letter-spacing: 2px;
}
.form-sub {
  font-size: 13px;
  color: #4a6080;
  margin: 0;
}

/* 验证码 */
.login-code {
  width: 33%;
  height: 44px;
  float: right;
  img { cursor: pointer; vertical-align: middle; height: 100%; border-radius: 6px; }
}
.login-code-img { height: 44px; }

/* ── ④ 底部版权 ── */
.login-footer {
  position: absolute;
  bottom: 16px;
  left: 0; right: 0;
  text-align: center;
  color: rgba(148,163,184,0.5);
  font-size: 12px;
  letter-spacing: 1px;
  z-index: 5;
}
</style>
