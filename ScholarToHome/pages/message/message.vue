<template>
  <view class="message-page">
    <!-- 会话列表 -->
    <view class="session-list">
      <!-- 加载状态 -->
      <view v-if="isLoading" class="loading-container">
        <uni-load-more status="loading" content="正在加载..."></uni-load-more>
      </view>

      <!-- 会话列表内容 -->
      <block v-else>
        <block v-for="session in sessions" :key="session.id">
          <!-- 左滑删除组件 -->
          <view class="swipe-item">
            <uni-swipe-action>
              <uni-swipe-action-item :right-options="swipeOptions" @click="onSwipeClick(session)">
                <view class="session-item" @tap="goToChat(session)">
                  <!-- 头像区域 -->
                  <view class="avatar-container">
                    <image 
                      :src="session.avatar || '/static/images/default-avatar.png'" 
                      class="avatar"
                      mode="aspectFill"
                    />
                    <!-- 未读消息角标 -->
                    <view v-if="session.unreadCount > 0" class="unread-badge">
                      {{ session.unreadCount > 99 ? '99+' : session.unreadCount }}
                    </view>
                  </view>

                  <!-- 会话信息 -->
                  <view class="session-info">
                    <view class="session-top">
                      <text class="session-name">{{ session.name }}</text>
                      <text class="session-time">{{ formatTime(session.time) }}</text>
                    </view>
                    <view class="session-bottom">
                      <text class="last-message">{{ session.lastMessage }}</text>
                    </view>
                  </view>
                </view>
              </uni-swipe-action-item>
            </uni-swipe-action>
          </view>
        </block>

        <!-- 空状态 -->
        <view v-if="!isLoading && sessions.length === 0" class="empty-state">
          <image class="empty-image" src="/static/uni.png" mode="aspectFit" />
          <text class="empty-text">暂无聊天记录</text>
        </view>
      </block>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      sessions: [],
      isLoading: false,
      swipeOptions: [
        {
          text: '删除',
          style: {
            backgroundColor: '#ff3b30'
          }
        }
      ]
    }
  },

  onLoad() {
    this.loadSessions()
  },

  onShow() {
    // 页面显示时刷新会话列表
    this.loadSessions()
  },

  onPullDownRefresh() {
    // 下拉刷新
    this.loadSessions()
    setTimeout(() => {
      uni.stopPullDownRefresh()
    }, 1000)
  },

  methods: {
    // 加载会话列表
    async loadSessions() {
      if (this.isLoading) return

      this.isLoading = true

      try {
        const token = uni.getStorageSync('token')
        if (!token) {
          uni.showToast({
            title: '请先登录',
            icon: 'none'
          })
          this.isLoading = false
          return
        }

        const res = await uni.request({
          url: 'http://localhost:8080/chat/sessions',
          method: 'GET',
          header: {
            'Authorization': token
          }
        })

        console.log('获取会话列表响应:', res)

        if (res.data.code === 200) {
          this.sessions = res.data.data.map(session => ({
            id: session.sessionId,
            name: session.otherUserNickname,
            avatar: session.otherUserAvatar,
            lastMessage: session.lastMsgContent,
            time: session.updateTime,
            unreadCount: session.unreadCount,
            userId: session.otherUserId,
            teacherId: session.teacherId,
            parentId: session.parentId
          }))
        } else {
          uni.showToast({
            title: res.data.message || '获取会话列表失败',
            icon: 'none'
          })
          // 使用模拟数据作为备选
          this.sessions = this.getMockSessions()
        }
      } catch (error) {
        console.error('获取会话列表失败:', error)
        uni.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none'
        })
        // 使用模拟数据作为备选
        this.sessions = this.getMockSessions()
      } finally {
        this.isLoading = false
      }
    },

    // 模拟数据（备用）
    getMockSessions() {
      return [
        {
          id: 1,
          name: '数理化',
          avatar: '/static/images/avatar1.png',
          lastMessage: '你好，请问什么时候可以开始上课？',
          time: new Date().toISOString(),
          unreadCount: 2,
          userId: 1001,
          teacherId: 1001,
          parentId: null
        },
        {
          id: 2,
          name: '五年家教经验',
          avatar: '/static/images/avatar2.png',
          lastMessage: '你好你好',
          time: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(),
          unreadCount: 0,
          userId: 1002,
          teacherId: 1002,
          parentId: null
        }
      ]
    },

    // 左滑删除点击事件
    async onSwipeClick(session) {
      uni.showModal({
        title: '确认删除',
        content: `确定要删除与 ${session.name} 的会话吗？`,
        confirmColor: '#ff3b30',
        success: async (res) => {
          if (res.confirm) {
            await this.deleteSession(session.id)
          }
        }
      })
    },

    // 删除会话
    async deleteSession(sessionId) {
      try {
        uni.showLoading({
          title: '删除中...'
        })

        const token = uni.getStorageSync('token')
        const res = await uni.request({
          url: `http://localhost:8080/chat/session/${sessionId}`,
          method: 'DELETE',
          header: {
            'Authorization': token
          }
        })

        uni.hideLoading()

        if (res.data.code === 200) {
          // 从列表中移除
          this.sessions = this.sessions.filter(session => session.id !== sessionId)
          uni.showToast({
            title: '删除成功',
            icon: 'success'
          })
        } else {
          uni.showToast({
            title: res.data.message || '删除失败',
            icon: 'none'
          })
        }
      } catch (error) {
        uni.hideLoading()
        uni.showToast({
          title: '删除失败',
          icon: 'none'
        })
        console.error('删除会话失败:', error)
      }
    },

    // 跳转到聊天页面
    goToChat(session) {
      // 获取当前用户信息
      const userInfo = uni.getStorageSync('userInfo')
      if (!userInfo) {
        uni.showModal({
          title: '提示',
          content: '请先登录',
          success: (res) => {
            if (res.confirm) {
              uni.navigateTo({
                url: '/subpackage/login/login'
              })
            }
          }
        })
        return
      }

      // 构建聊天页面参数
      const params = {
        sessionId: session.id,
        otherUserId: session.userId,
        otherUserName: session.name,
        otherUserAvatar: session.avatar
      }

      // 如果是家长，传递教员ID；如果是教员，传递家长ID
      if (userInfo.userType === 1) { // 教员
        params.parentId = session.userId
      } else { // 家长
        params.teacherId = session.userId
      }

      uni.navigateTo({
        url: `/subpackage/chat/chat?${Object.keys(params).map(key => `${key}=${encodeURIComponent(params[key])}`).join('&')}`
      })
    },

    // 格式化时间显示
    formatTime(time) {
      if (!time) return ''
      
      const date = new Date(time)
      const now = new Date()
      const diff = now.getTime() - date.getTime()
      
      // 今天
      if (date.toDateString() === now.toDateString()) {
        return this.formatTimeToday(date)
      }
      
      // 昨天
      const yesterday = new Date(now)
      yesterday.setDate(yesterday.getDate() - 1)
      if (date.toDateString() === yesterday.toDateString()) {
        return '昨天'
      }
      
      // 一周内
      if (diff < 7 * 24 * 60 * 60 * 1000) {
        const days = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
        return days[date.getDay()]
      }
      
      // 更早的时间
      const month = date.getMonth() + 1
      const day = date.getDate()
      return `${month}月${day}日`
    },

    // 格式化今天的时间
    formatTimeToday(date) {
      const hours = date.getHours()
      const minutes = date.getMinutes()
      
      // 转换为12小时制
      const period = hours >= 12 ? '下午' : '上午'
      const displayHours = hours > 12 ? hours - 12 : hours
      
      return `${period} ${displayHours}:${minutes.toString().padStart(2, '0')}`
    }
  }
}
</script>

<style lang="scss" scoped>
.message-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

// 会话列表样式
.session-list {
  background: #ffffff;
  
  .swipe-item {
    border-bottom: 1rpx solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
  }
  
  .session-item {
    display: flex;
    align-items: center;
    padding: 24rpx 32rpx;
    background: #ffffff;
    
    &:active {
      background-color: #f8f8f8;
    }
  }
  
  .avatar-container {
    position: relative;
    margin-right: 24rpx;
    
    .avatar {
      width: 96rpx;
      height: 96rpx;
      border-radius: 16rpx;
      background-color: #f0f0f0;
    }
    
    .unread-badge {
      position: absolute;
      top: -8rpx;
      right: -8rpx;
      background: #ff3b30;
      color: #ffffff;
      font-size: 20rpx;
      min-width: 36rpx;
      height: 36rpx;
      border-radius: 18rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 0 8rpx;
    }
  }
  
  .session-info {
    flex: 1;
    min-width: 0;
  }
  
  .session-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12rpx;
    
    .session-name {
      font-size: 32rpx;
      font-weight: 500;
      color: #333333;
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .session-time {
      font-size: 24rpx;
      color: #999999;
      margin-left: 16rpx;
    }
  }
  
  .session-bottom {
    .last-message {
      font-size: 28rpx;
      color: #666666;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      display: block;
    }
  }
}

// 加载状态
.loading-container {
  padding: 40rpx;
  text-align: center;
}

// 空状态样式
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;
  
  .empty-image {
    width: 240rpx;
    height: 240rpx;
    margin-bottom: 32rpx;
    opacity: 0.6;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999999;
  }
}

// 响应式适配
@media (max-width: 375px) {
  .session-item {
    padding: 20rpx 24rpx !important;
  }
  
  .avatar {
    width: 80rpx !important;
    height: 80rpx !important;
  }
}
</style>