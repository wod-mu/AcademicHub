<template>
  <view class="invite-container">

    <view class="content">
      <view class="invite-card">
        <view class="card-title">邀请好友注册，获赠会员时长</view>
        <view class="card-desc">每成功邀请一位好友，您将获得3天会员时长</view>
        
        <view class="invite-code">
          <text class="code-label">您的邀请码</text>
          <text class="code-value">{{ userInfo.id || '119526' }}</text>
        </view>
        
        <button class="invite-btn" @click="handleInvite">分享邀请链接</button>
        
        <view class="invite-stats">
          <view class="stat-item">
            <text class="stat-number">{{ inviteCount }}</text>
            <text class="stat-label">已邀请好友</text>
          </view>
          <view class="stat-item">
            <text class="stat-number">{{ rewardDays }}</text>
            <text class="stat-label">获得会员天数</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      userInfo: {},
      inviteCount: 5,
      rewardDays: 15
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
    
    handleInvite() {
      uni.showModal({
        title: '邀请好友',
        content: '复制邀请链接发送给好友，好友注册后您将获得会员时长',
        confirmText: '复制链接',
        success: (res) => {
          if (res.confirm) {
            uni.setClipboardData({
              data: `https://example.com/invite?code=${this.userInfo.id || '119526'}`,
              success: () => {
                uni.showToast({
                  title: '链接已复制',
                  icon: 'success'
                });
              }
            });
          }
        }
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.invite-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 40rpx 30rpx;
}

.invite-card {
  background-color: white;
  border-radius: 20rpx;
  padding: 40rpx;
  text-align: center;
}

.card-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.card-desc {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 40rpx;
}

.invite-code {
  background-color: #f5f5f5;
  border-radius: 12rpx;
  padding: 30rpx;
  margin-bottom: 40rpx;
}

.code-label {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-bottom: 10rpx;
}

.code-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #00c853;
  display: block;
}

.invite-btn {
  width: 100%;
  height: 80rpx;
  background-color: #00c853;
  color: white;
  border-radius: 40rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
  margin-bottom: 40rpx;
}

.invite-stats {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 36rpx;
  font-weight: bold;
  color: #00c853;
  margin-bottom: 10rpx;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
}
</style>