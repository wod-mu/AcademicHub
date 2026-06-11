<template>
	<view class="my-container">
		<!-- 未登录遮罩层 -->
		<view class="login-mask" v-if="!isLoggedIn" @click="navigateToLogin">
			<view class="login-prompt">
				<text class="prompt-text">点击任意位置登录</text>
				<view class="prompt-arrow">↓</view>
			</view>
		</view>

		<!-- 顶部用户信息区域 -->
		<view class="user-header">
			<view class="user-avatar">
				<image class="avatar-img" :src="isLoggedIn ? userInfo.avatarUrl : '/static/tab_icons/mine-active.png'"
					mode="aspectFill"></image>
			</view>
			<view class="user-info">
				<text class="user-name">{{ isLoggedIn ? userInfo.nickname : '立即登录' }}</text>
				<text class="user-id" v-if="isLoggedIn">ID: {{ userInfo.id }}</text>
				<text class="user-desc" v-if="isLoggedIn && userInfo.description">{{ userInfo.description }}</text>
				<text class="user-desc" v-if="isLoggedIn && !userInfo.description">未填写简介~</text>
				<text class="user-privacy"
					v-if="isLoggedIn">{{userInfo.gender==1?'男':(userInfo.gender==2?'女':'保密')}}</text>
			</view>
		</view>

		<!-- 功能列表区域 -->
		<view class="function-list">
			<!-- 我的会员 -->
			<view class="function-item" @click="checkLogin(navigateToMember)">
				<view class="item-left">
					<view class="item-icon member-icon">✔️</view>
					<text class="item-text">我的会员</text>
				</view>
				<view class="item-right">
					<text class="item-status" v-if="isLoggedIn">{{ userInfo.isMember ? '已开通' : '未开通' }}</text>
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 邀请好友 -->
			<view class="function-item" @click="checkLogin(navigateToInvite)">
				<view class="item-left">
					<image class="item-icon" src="/static/fonts/invite-icon.png"></image>
					<text class="item-text">邀请朋友注册，获赠会员时长</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 设置 -->
			<view class="function-item" @click="checkLogin(navigateToSettings)">
				<view class="item-left">
					<image class="item-icon" src="/static/fonts/settings-icon.png"></image>
					<text class="item-text">设置</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				isLoggedIn: false,
				userInfo: {
					id: '',
					nickname: '',
					avatarUrl: '',
					description: '',
					isMember: false,
					gender: '保密'
				}
			};
		},

		onLoad() {
			this.checkLoginStatus();
		},

		onShow() {
			// 每次页面显示时检查登录状态
			this.checkLoginStatus();
		},
		onHide() {
			console.log("页面隐藏");
			const token = uni.getStorageSync('token');
			uni.request({
				url: 'http://localhost:8080/user/token/verify',
				method: 'GET',
				header: {
					'Authorization': token,
				},
				success: (res) => {
					if (res.data.code === 200) {
						this.isLoggedIn=true;
						// 存储更新用户信息
						const userInfo = res.data.data;
						uni.removeStorageSync('userInfo');
						uni.setStorageSync('userInfo', userInfo);
						
						// 如果返回的userInfo中有token，也存储起来
						if (userInfo.token) {
							uni.removeStorageSync('token');
							uni.setStorageSync('token', userInfo.token);
						}
					} else {
						reject(new Error(res.data.message || '有点出错了~'));
					}
				},
				fail: (err) => {
					reject(new Error('网络错误，请检查网络连接'));
				}
			});
		},
		

		methods: {
			// 检查登录状态
			checkLoginStatus() {
				try {
					const userInfo = uni.getStorageSync('userInfo');
					
					//获取到原token
					const token = uni.getStorageSync('token');
					if(!token){
						this.isLoggedIn = false;
						this.userInfo = {
							id: '',
							nickname: '',
							avatarUrl: '',
							description: '',
							isMember: false,
							gender: '保密'
						};
					}else{
						this.isLoggedIn=true;
						this.userInfo=userInfo;
					}
				} catch (error) {
					console.error('检查登录状态失败:', error);
					this.isLoggedIn = false;
				}
			},

			// 检查登录状态并执行回调
			checkLogin(callback) {
				if (!this.isLoggedIn) {
					this.navigateToLogin();
					return false;
				}
				if (callback && typeof callback === 'function') {
					callback();
				}
				return true;
			},

			// 跳转到登录页面
			navigateToLogin() {
				uni.navigateTo({
					url: '/subpackage/login/login'
				});
			},

			// 跳转到会员页面
			navigateToMember() {
				uni.navigateTo({
					url: '/subpackage/member/member'
				});
			},

			// 跳转到邀请页面
			navigateToInvite() {
				uni.navigateTo({
					url: '/subpackage/invite/invite'
				});
			},

			// 跳转到设置页面
			navigateToSettings() {
				uni.navigateTo({
					url: '/subpackage/settings/settings'
				});
			}
		}
	};
</script>

<style lang="scss" scoped>
	.my-container {
		background-color: #f5f5f5;
		min-height: 100vh;
		position: relative;
	}

	/* 未登录遮罩层 */
	.login-mask {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		z-index: 999;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.login-prompt {
		display: flex;
		flex-direction: column;
		align-items: center;
		background-color: white;
		padding: 40rpx;
		border-radius: 20rpx;
		box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.3);
	}

	.prompt-text {
		font-size: 32rpx;
		color: #333;
		margin-bottom: 20rpx;
	}

	.prompt-arrow {
		font-size: 48rpx;
		color: #00c853;
		animation: bounce 1s infinite;
	}

	@keyframes bounce {

		0%,
		100% {
			transform: translateY(0);
		}

		50% {
			transform: translateY(-10rpx);
		}
	}

	/* 用户头部区域 */
	.user-header {
		display: flex;
		align-items: center;
		padding: 40rpx 30rpx;
		background: linear-gradient(135deg, #00c853 0%, #4caf50 100%);
		color: white;
	}

	.user-avatar {
		width: 120rpx;
		height: 120rpx;
		border-radius: 50%;
		overflow: hidden;
		margin-right: 30rpx;
		border: 4rpx solid rgba(255, 255, 255, 0.3);
	}

	.avatar-img {
		width: 100%;
		height: 100%;
	}

	.user-info {
		display: flex;
		flex-direction: column;
		flex: 1;
	}

	.user-name {
		font-size: 36rpx;
		font-weight: bold;
		margin-bottom: 8rpx;
	}

	.user-id {
		font-size: 24rpx;
		opacity: 0.8;
		margin-bottom: 8rpx;
	}

	.user-desc {
		font-size: 24rpx;
		opacity: 0.8;
		margin-bottom: 8rpx;
	}

	.user-privacy {
		font-size: 22rpx;
		opacity: 0.7;
		background-color: rgba(255, 255, 255, 0.2);
		padding: 4rpx 12rpx;
		border-radius: 12rpx;
		align-self: flex-start;
	}

	/* 功能列表 */
	.function-list {
		background-color: white;
		margin: 20rpx;
		border-radius: 16rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
	}

	.function-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;

		&:last-child {
			border-bottom: none;
		}
	}

	.item-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.item-icon {
		width: 40rpx;
		height: 40rpx;
		margin-right: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.member-icon {
		font-size: 32rpx;
		color: #00c853;
	}

	.item-text {
		font-size: 30rpx;
		color: #333;
		flex: 1;
	}

	.item-right {
		display: flex;
		align-items: center;
	}

	.item-status {
		font-size: 26rpx;
		color: #ff8c00;
		margin-right: 15rpx;
	}

	.arrow {
		font-size: 32rpx;
		color: #999;
	}
</style>