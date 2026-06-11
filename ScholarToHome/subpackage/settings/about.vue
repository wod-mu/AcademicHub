<template>
  <view class="about-container">

    <view class="content">
      <!-- 应用信息 -->
      <view class="app-info">
        <image class="app-logo" src="/static/fonts/fa-teacher.png"></image>
        <text class="app-name">学霸到家</text>
        <text class="app-version">版本 1.0.0</text>
      </view>

      <!-- 功能列表 -->
      <view class="about-list">
        <view class="about-item" @click="checkUpdate">
          <text class="item-text">检查更新</text>
          <view class="item-right">
            <text class="item-desc">已是最新版本</text>
            <text class="arrow">></text>
          </view>
        </view>

        <view class="about-item" @click="userAgreement">
          <text class="item-text">用户协议</text>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>

        <view class="about-item" @click="privacyPolicy">
          <text class="item-text">隐私政策</text>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>

        <view class="about-item" @click="contactUs">
          <text class="item-text">联系我们</text>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>

        <view class="about-item" @click="feedback">
          <text class="item-text">意见反馈</text>
          <view class="item-right">
            <text class="arrow">></text>
          </view>
        </view>
      </view>

      <!-- 版权信息 -->
      <view class="copyright">
        <text class="copyright-text">© 2025 学霸到家 版权所有</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  methods: {
    goBack() {
      uni.navigateBack();
    },
    
    checkUpdate() {
      uni.showToast({
        title: '已是最新版本',
        icon: 'success'
      });
    },
    
    userAgreement() {
      uni.showToast({
        title: '用户协议',
        icon: 'none'
      });
    },
    
    privacyPolicy() {
      uni.showToast({
        title: '隐私政策',
        icon: 'none'
      });
    },
    
    contactUs() {
      uni.showToast({
        title: '联系我们',
        icon: 'none'
      });
    },
    
    feedback() {
      uni.showToast({
        title: '意见反馈',
        icon: 'none'
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.about-container {
  background-color: #f5f5f5;
  min-height: 100vh;
}

.content {
  padding: 40rpx 0;
}

.app-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}

.app-logo {
  width: 120rpx;
  height: 120rpx;
  border-radius: 24rpx;
  margin-bottom: 20rpx;
}

.app-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.app-version {
  font-size: 28rpx;
  color: #666;
}

.about-list {
  background-color: white;
  margin: 0 30rpx;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.about-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.item-text {
  font-size: 32rpx;
  color: #333;
}

.item-right {
  display: flex;
  align-items: center;
}

.item-desc {
  font-size: 28rpx;
  color: #999;
  margin-right: 15rpx;
}

.arrow {
  font-size: 32rpx;
  color: #999;
}

.copyright {
  text-align: center;
  margin-top: 60rpx;
  padding: 0 30rpx;
}

.copyright-text {
  font-size: 24rpx;
  color: #999;
}
</style>