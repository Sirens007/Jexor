<template>
  <div class="login-page">
    <div class="orange"> </div>
    <div class="blue"></div>
    <div class="blue small"></div>
    <div class="login-box">
      <div class="logo-box">
        <div class="right">
            <div class="sys-name">Jexor 管理后台</div>
            <div class="sys-sub-name">管理员登录</div>
        </div>
      </div>
      <div class="form-box">
        <div class="form-item">
          <img src="../assets/images/shouji.png">
          <el-input v-model="userAccount" placeholder="请输入账号" />
          <!-- <el-input v-model="input" style="width: 240px" placeholder="Please input" /> -->
        </div>
        <div class="form-item">
          <img src="../assets/images/yanzhengma.png">
          <el-input v-model="password"  type="password" show-password placeholder="请输入密码" />
        </div>
        <div class="submit-box" @click="loginFun">
          登录
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import { loginService } from '@/apis/suser'
import { setToken } from '@/utils/cookie'
import router from '@/router'

const userAccount = ref('')
const password = ref('')

async function loginFun() {
try {
    const loginResult = await loginService(userAccount.value, password.value)
    router.push("/oj/layout")
    setToken(loginResult.data)
  } catch (error) {
    console.log("error:", error)
  }
}


</script>



<style lang="scss" scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  position: relative;
  overflow: hidden;

  .login-box {
    overflow: hidden;

    // 登录框入场动画
    animation: login-enter 0.6s ease-out both;

    .logo-box {
      display: flex;
      align-items: center;
      margin-bottom: 30px;

      img {
        width: 68px;
        height: 68px;
        margin-right: 16px;
      }

      .sys-name {
        height: 33px;
        font-family: PingFangSC, PingFang SC;
        font-weight: 600;
        font-size: 24px;
        color: #222222;
        line-height: 33px;
        margin-bottom: 13px;
      }

      .sys-sub-name {
        height: 22px;
        font-family: PingFangSC, PingFang SC;
        font-weight: 400;
        font-size: 16px;
        color: #222222;
        line-height: 22px;
      }
    }

    :deep(.form-box) {
      .submit-box {
        margin-top: 42px;
        width: 100%;
        height: 48px;
        background: #32C5FF;
        border-radius: 8px;
        cursor: pointer;
        display: flex;
        justify-content: center;
        align-items: center;
        font-family: PingFangSC, PingFang SC;
        font-weight: 600;
        font-size: 16px;
        color: #FFFFFF;
        letter-spacing: 1px;

        // 按钮过渡效果
        transition: all 0.2s ease;

        // 鼠标悬停
        &:hover {
          background: #20B5F0;
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(50, 197, 255, 0.3);
        }

        // 鼠标点击
        &:active {
          transform: scale(0.97);
          box-shadow: none;
        }
      }

      .form-item {
        display: flex;
        align-items: center;
        width: 100%;
        height: 48px;
        background: #F8F8F8;
        border-radius: 8px;
        margin-bottom: 22px;
        position: relative;

        // 输入框过渡效果
        transition: all 0.25s ease;

        // 输入框聚焦
        &:focus-within {
          background: #FFFFFF;
          box-shadow: 0 0 0 2px rgba(50, 197, 255, 0.3);
        }

        .code-btn-box {
          position: absolute;
          right: 0;
          width: 151px;
          height: 48px;
          background: #32C5FF;
          border-radius: 8px;
          top: 0;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;

          span {
            font-family: PingFangSC, PingFang SC;
            font-weight: 400;
            font-size: 16px;
            color: #FFFFFF;
          }
        }

        .error-tip {
          position: absolute;
          width: 140px;
          text-align: right;
          padding-right: 12px;
          height: 20px;
          font-family: PingFangSC, PingFang SC;
          font-weight: 400;
          font-size: 14px;
          color: #FD4C40;
          line-height: 20px;
          right: 0;

          &.bottom {
            right: 157px;
          }
        }

        .el-input {
          flex: 1;
          min-width: 0;
          width: 0;
          font-family: PingFangSC, PingFang SC;
          font-weight: 400;
          font-size: 16px;
          color: #222222;
        }

        .el-input__wrapper {
          border: none;
          box-shadow: none;
          background: transparent;
          width: 100%;
          padding-left: 0;
        }

        img {
          width: 24px;
          height: 24px;
          margin: 0 18px;
        }
      }
    }

    // 登录框尺寸调整
    width: 520px;
    min-height: 370px;
    box-sizing: border-box;
    background: #FFFFFF;
    box-shadow: 0px 0px 6px 0px rgba(0, 0, 0, 0.1);
    border-radius: 10px;
    opacity: 0.9;
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    z-index: 2;
    padding: 40px 48px;
  }

  &::after {
    position: absolute;
    top: 0;
    left: 0;
    height: 100vh;
    bottom: 0;
    right: 0;
    background: rgba(255, 255, 255, .8);
    z-index: 1;
    content: '';
  }

  .orange {
    background: #F0714A;
    width: 498px;
    height: 498px;
    border-radius: 50%;
    background: #F0714A;
    opacity: 0.67;
    filter: blur(50px);
    left: 14.2%;
    top: 41%;
    position: absolute;
  }

  .blue {
    width: 334px;
    height: 334px;
    background: #32C5FF;
    opacity: 0.67;
    filter: blur(50px);
    left: 14.2%;
    top: 42%;
    position: absolute;
    top: 16.3%;
    left: 80.7%;

    &.small {
      width: 186px;
      height: 186px;
      top: 8.2%;
      left: 58.2%;
    }
  }
}

// 登录框淡入上浮动画
@keyframes login-enter {
  from {
    opacity: 0;
    transform: translate(-50%, calc(-50% + 20px));
  }

  to {
    opacity: 0.9;
    transform: translate(-50%, -50%);
  }
}
</style>
