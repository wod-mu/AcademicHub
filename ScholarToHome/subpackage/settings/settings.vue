<template>
	<view class="settings-container">


		<!-- 设置列表 -->
		<view class="settings-list">
			<!-- 个人资料 -->
			<view class="settings-item" @click="navigateToProfile">
				<view class="item-left">
					<view class="item-icon profile-icon">👤</view>
					<text class="item-text">个人资料</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 账号 -->
			<view class="settings-item" @click="navigateToAccount">
				<view class="item-left">
					<view class="item-icon account-icon">🔐</view>
					<text class="item-text">账号</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 隐私 -->
			<view class="settings-item" @click="navigateToPrivacy">
				<view class="item-left">
					<view class="item-icon privacy-icon">🛡️</view>
					<text class="item-text">隐私</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 关于 -->
			<view class="settings-item" @click="navigateToAbout">
				<view class="item-left">
					<view class="item-icon about-icon">ℹ️</view>
					<text class="item-text">关于</text>
				</view>
				<view class="item-right">
					<text class="arrow">></text>
				</view>
			</view>
		</view>

		<!-- 退出登录按钮 -->
		<view class="logout-section">
			<button class="logout-btn" @click="handleLogout">退出登录</button>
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
			// 加载用户信息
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

			// 返回上一页
			goBack() {
				uni.navigateBack();
			},

			// 跳转到个人资料
			navigateToProfile() {
				uni.navigateTo({
					url: '/subpackage/settings/profile'
				});
			},

			// 跳转到账号设置
			navigateToAccount() {
				uni.navigateTo({
					url: '/subpackage/settings/account'
				});
			},

			// 跳转到隐私设置
			navigateToPrivacy() {
				uni.navigateTo({
					url: '/subpackage/settings/privacy'
				});
			},

			// 跳转到关于页面
			navigateToAbout() {
				uni.navigateTo({
					url: '/subpackage/settings/about'
				});
			},

			// 处理退出登录
			handleLogout() {
				uni.showModal({
					title: '确认退出',
					content: '确定要退出登录吗？',
					confirmColor: '#ff3b30',
					success: (res) => {
						if (res.confirm) {
							this.performLogout();
						}
					}
				});
			},

			// 执行退出登录
			async performLogout() {
				uni.showLoading({
					title: '退出中...'
				});

				const token = uni.getStorageSync('token')

				uni.request({
					url: 'http://localhost:8080/user/logout',
					method: 'POST',
					header: {
						'Authorization': token,
					},
					success: (res) => {
						console.log('请求成功:', res.data)
					},
					fail: (err) => {
						console.log('请求失败:', err)
					}
				})


				// 模拟退出过程
				setTimeout(() => {

					// 清除登录状态
					uni.removeStorageSync('userInfo');
					uni.removeStorageSync('token');

					uni.hideLoading();
					uni.showToast({
						title: '已退出登录',
						icon: 'success'
					});

					// 跳转到登录页面或首页
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/my/my'
						});
					}, 1500);
				}, 1000);
			}
		}
	};
</script>

<style lang="scss" scoped>
	.settings-container {
		background-color: #f5f5f5;
		min-height: 100vh;
	}

	/* 设置列表 */
	.settings-list {
		background-color: white;
		margin: 20rpx;
		border-radius: 16rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
	}

	.settings-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;

		&:last-child {
			border-bottom: none;
		}

		&:active {
			background-color: #f8f8f8;
		}
	}

	.item-left {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.item-icon {
		width: 48rpx;
		height: 48rpx;
		margin-right: 20rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 36rpx;
	}

	.profile-icon {
		color: #007AFF;
	}

	.account-icon {
		color: #34C759;
	}

	.privacy-icon {
		color: #FF9500;
	}

	.about-icon {
		color: #5856D6;
	}

	.item-text {
		font-size: 32rpx;
		color: #333;
	}

	.item-right {
		display: flex;
		align-items: center;
	}

	.arrow {
		font-size: 32rpx;
		color: #999;
	}

	/* 退出登录按钮 */
	.logout-section {
		padding: 40rpx 30rpx;
	}

	.logout-btn {
		width: 100%;
		height: 96rpx;
		background-color: white;
		color: #ff3b30;
		border: 2rpx solid #ff3b30;
		border-radius: 48rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 32rpx;
		font-weight: bold;

		&:active {
			background-color: #ff3b30;
			color: white;
		}
	}
</style>