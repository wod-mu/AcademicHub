<template>
  <view class="member-container">

    <view class="content">
      <view class="member-card" :class="{ active: userInfo.isMember }">
        <view class="card-header">
          <text class="card-title">{{ userInfo.isMember ? '会员已开通' : '开通会员' }}</text>
          <text class="card-price">{{ userInfo.isMember ? '已付费' : '¥29.9/月' }}</text>
        </view>
        <view class="card-benefits">
          <text class="benefit-item">专属标识</text>
          <text class="benefit-item">优先推荐</text>
          <text class="benefit-item">更多功能</text>
        </view>
        <button class="card-btn" @click="handleMemberAction">
          {{ userInfo.isMember ? '续费会员' : '立即开通' }}
        </button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: {}
    };
  },
  
  onLoad() {
    this.loadUserInfo();
  },
  
  methods: {
    loadUserInfo() {
      try {
        const userInfo = uni.getStorageSync('userInfo');
        if (userInfo) {
          this.userInfo = userInfo;
        }
      } catch (error) {
        console.error('加载用户信息失败:', error);
      }
    },
    
    goBack() {
      uni.navigateBack();
    },
    
    handleMemberAction() {
      if (this.userInfo.isMember) {
        uni.showToast({
          title: '续费功能开发中',
          icon: 'none'
        });
      } else {
        uni.showToast({
          title: '开通功能开发中',
          icon: 'none'
        });
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.member-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 40rpx 30rpx;
}

.member-card {
  background: linear-gradient(135deg, #ff8c00 0%, #ffa726 100%);
  border-radius: 20rpx;
  padding: 40rpx;
  color: white;
  
  &.active {
    background: linear-gradient(135deg, #00c853 0%, #4caf50 100%);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.card-title {
  font-size: 36rpx;
  font-weight: bold;
}

.card-price {
  font-size: 32rpx;
  font-weight: bold;
}

.card-benefits {
  display: flex;
  margin-bottom: 40rpx;
}

.benefit-item {
  font-size: 24rpx;
  padding: 8rpx 16rpx;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 20rpx;
  margin-right: 20rpx;
}

.card-btn {
  width: 100%;
  height: 80rpx;
  background-color: white;
  color: #ff8c00;
  border-radius: 40rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
  
  .active & {
    color: #00c853;
  }
}
</style>