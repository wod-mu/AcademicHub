<template>
	<view class="container">
		<view class="user-info-card">
			<view class="info-item">
				<text class="label">手机号</text>
				<text class="value">{{phoneNumber}}</text>
			</view>
		</view>
		
		<view class="action-card">
			<button class="logout-btn" @tap="handleLogout">注销账号</button>
		</view>
		
		<!-- 注销确认模态框 -->
		<view class="modal" v-if="showModal">
			<view class="modal-content">
				<view class="modal-header">
					<text class="modal-title">确认注销账号</text>
				</view>
				<view class="modal-body">
					<text class="modal-text">账号注销后，您的所有数据将被永久删除且无法恢复，请谨慎操作！</text>
				</view>
				<view class="modal-footer">
					<button class="modal-btn cancel-btn" @tap="cancelLogout">取消</button>
					<button class="modal-btn confirm-btn" @tap="confirmLogout">确认注销</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				phoneNumber: '',
				showModal: false
			};
		},
		onLoad() {
			// 页面加载时从本地存储获取手机号
			this.getPhoneNumber();
		},
		methods: {
			getPhoneNumber() {
				// 尝试从本地存储获取userinfo对象
				try {
					const userInfo = uni.getStorageSync('userInfo');
					if (userInfo && userInfo.phone) {
						this.phoneNumber = userInfo.phone;
					} else {
						// 如果本地存储中没有，设置默认值并保存
						this.phoneNumber = '???';
						this.savePhoneNumber();
					}
				} catch (e) {
					console.error('获取本地存储失败:', e);
					this.phoneNumber = '???';
				}
			},
			savePhoneNumber() {
				// 将手机号保存到本地存储的userinfo对象中
				try {
					let userInfo = uni.getStorageSync('userInfo') || {};
					userInfo.phone = this.phoneNumber;
					uni.setStorageSync('userinfo', userInfo);
				} catch (e) {
					console.error('保存到本地存储失败:', e);
				}
			},
			handleLogout() {
				// 显示注销确认模态框
				this.showModal = true;
			},
			cancelLogout() {
				// 取消注销
				this.showModal = false;
			},
			confirmLogout() {
				// 确认注销账号
				this.showModal = false;
				
				// 显示注销中提示
				uni.showLoading({
					title: '注销中...',
					mask: true
				});
				
				// 模拟注销过程
				setTimeout(() => {
					// 清除本地存储的userinfo数据
					try {
						// 方法1: 完全删除userinfo
						uni.removeStorageSync('userInfo');
					} catch (e) {
						console.error('清除本地存储失败:', e);
					}
					
					// 隐藏加载提示
					uni.hideLoading();
					
					// 显示注销成功提示
					uni.showToast({
						title: '账号已注销',
						icon: 'success',
						duration: 1500
					});
					
					// 延迟后跳转到"我的"界面
					setTimeout(() => {
						uni.switchTab({
							url: '/pages/my/my'
						});
					}, 1500);
				}, 1500);
			}
		}
	}
</script>

<style lang="scss">
	// 定义颜色变量
	$primary-color: #007aff;
	$text-color: #333;
	$secondary-text: #666;
	$border-color: #e0e0e0;
	$background-color: #f5f7fa;
	$card-bg: #ffffff;
	$danger-color: #ff3b30;
	
	.container {
		padding: 30rpx;
		background-color: $background-color;
		min-height: 100vh;
	}
	
	.user-info-card, .action-card {
		background-color: $card-bg;
		border-radius: 16rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
		margin-bottom: 30rpx;
		overflow: hidden;
	}
	
	.info-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 36rpx 30rpx;
		border-bottom: 1rpx solid $border-color;
		
		&:last-child {
			border-bottom: none;
		}
		
		.label {
			font-size: 32rpx;
			color: $text-color;
			font-weight: 500;
		}
		
		.value {
			font-size: 32rpx;
			color: $secondary-text;
		}
	}
	
	.logout-btn {
		width: 100%;
		background-color: transparent;
		border: none;
		color: $danger-color;
		font-size: 32rpx;
		font-weight: 500;
		padding: 36rpx 30rpx;
		border-radius: 0;
		
		&:after {
			border: none;
		}
		
		&:active {
			background-color: rgba(255, 59, 48, 0.1);
		}
	}
	
	// 模态框样式
	.modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		justify-content: center;
		align-items: center;
		z-index: 999;
		
		.modal-content {
			background-color: $card-bg;
			border-radius: 20rpx;
			width: 600rpx;
			overflow: hidden;
			box-shadow: 0 10rpx 40rpx rgba(0, 0, 0, 0.2);
			
			.modal-header {
				padding: 40rpx 30rpx 20rpx;
				
				.modal-title {
					font-size: 36rpx;
					color: $text-color;
					font-weight: 600;
					text-align: center;
				}
			}
			
			.modal-body {
				padding: 20rpx 30rpx 40rpx;
				
				.modal-text {
					font-size: 28rpx;
					color: $secondary-text;
					line-height: 1.6;
					text-align: center;
				}
			}
			
			.modal-footer {
				display: flex;
				border-top: 1rpx solid $border-color;
				
				.modal-btn {
					flex: 1;
					background: none;
					border: none;
					padding: 30rpx;
					font-size: 32rpx;
					border-radius: 0;
					
					&:after {
						border: none;
					}
					
					&.cancel-btn {
						color: $secondary-text;
						border-right: 1rpx solid $border-color;
					}
					
					&.confirm-btn {
						color: $danger-color;
						font-weight: 500;
					}
				}
			}
		}
	}
</style>