<template>
  <view class="privacy-container">

    <view class="content">
      <view class="privacy-item">
        <text class="item-label">个人资料可见性</text>
        <view class="item-right">
          <text class="item-value">私密</text>
          <text class="arrow">></text>
        </view>
      </view>

      <view class="privacy-item">
        <text class="item-label">联系方式保护</text>
        <view class="item-right">
          <switch color="#00c853" checked />
        </view>
      </view>

      <view class="privacy-item">
        <text class="item-label">个性化推荐</text>
        <view class="item-right">
          <switch color="#00c853" checked />
        </view>
      </view>

      <view class="privacy-item">
        <text class="item-label">位置信息</text>
        <view class="item-right">
          <switch color="#00c853" />
        </view>
      </view>

      <view class="privacy-item" @click="viewPrivacyPolicy">
        <text class="item-label">隐私政策</text>
        <view class="item-right">
          <text class="arrow">></text>
        </view>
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
    
    viewPrivacyPolicy() {
      uni.showToast({
        title: '查看隐私政策',
        icon: 'none'
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.privacy-container {
  background-color: #f5f5f5;
  min-height: 100vh;
}

.content {
  background-color: white;
  margin-top: 20rpx;
}

.privacy-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.item-label {
  font-size: 32rpx;
  color: #333;
}

.item-right {
  display: flex;
  align-items: center;
}

.item-value {
  font-size: 32rpx;
  color: #666;
  margin-right: 20rpx;
}

.arrow {
  font-size: 32rpx;
  color: #999;
}
</style>