<template>
	<view class="container">
		<!-- 提示信息 -->
		<view class="tip-container">
			<text class="tip-text">编辑、发布家教信息</text>
		</view>

		<!-- 家教信息 -->
		<view class="card-container">
			<view class="card-item" @click="navigateToEdit">
				<view class="card-header">
					<text class="card-title">① 编辑家教信息</text>
					<text class="forward-icon">></text>
				</view>
				<view class="card-divider"></view>
			</view>

			<view class="card-item">
				<view class="toggle-container">
					<text class="toggle-title">② 发布家教信息</text>
					<switch class="toggle-switch" color="#00c853" :checked="isPublished" @change="handleSwitchChange" />
				</view>
				<text class="toggle-desc">如关闭此开关，您的信息将不会出现在家教列表</text>
				<view class="card-divider"></view>
			</view>

			<view class="card-item">
				<view class="update-container">
					<text class="update-title">发布日期：{{ lastUpdateDate ? formatDate(lastUpdateDate) : '暂未发布' }}</text>
					<button class="update-btn" @click="handleUpdateClick" :disabled="isUpdateDisabled">更新</button>
				</view>
				<text class="update-desc">每天可更新日期一次，有助于在家教列表中靠前</text>
			</view>
		</view>

		<!-- 身份认证 -->
		<view class="tip-container">
			<text class="tip-text">身份认证</text>
		</view>

		<view class="card-container">
			<view class="card-item" @click="navigateToCertification">
				<view class="card-header">
					<text class="card-title">认证信息</text>
					<text class="forward-icon">></text>
				</view>
				<view class="card-divider"></view>
				<view class="certification-info">
					<image class="certification-icon" src="/static/fonts/certification-icon.png"></image>
					<text class="certification-text">认证过的人会在列表显示认证标记。你可以不做认证，并不影响使用，但可能会降低预约成功机会。</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				isPublished: false, // 发布状态
				lastUpdateDate: null, // 最后更新日期
				updating: false // 更新状态中
			};
		},
		computed: {
			// 计算更新按钮是否禁用
			isUpdateDisabled() {
				if (!this.lastUpdateDate) return false;
				
				const today = new Date().toISOString().split('T')[0];
				const lastUpdate = new Date(this.lastUpdateDate).toISOString().split('T')[0];
				
				return today === lastUpdate;
			}
		},
		methods: {
			// 导航到编辑家教信息页面
			navigateToEdit() {
				uni.navigateTo({
					url: '/subpackage/edit_tutor_info/edit_tutor_info'
				});
			},
			// 导航到认证信息页面
			navigateToCertification() {
				uni.navigateTo({
					url: '/subpackage/certification/certification'
				});
			},
			// 处理开关状态变化
			async handleSwitchChange(e) {
				// 阻止事件冒泡
				e.stopPropagation && e.stopPropagation();
				
				const newValue = e.detail.value;
				
				// 如果正在更新中，直接返回
				if (this.updating) {
					return;
				}
				
				this.updating = true;
				
				try {
					// 显示加载中
					uni.showLoading({
						title: '更新中...',
						mask: true
					});
					
					// 调用后端接口更新状态
					const result = await this.updateTutorStatus();
					
					if (result) {
						// 更新成功，更新本地状态
						this.isPublished = newValue;
						
						// 如果开启发布，自动设置更新日期
						if (newValue && !this.lastUpdateDate) {
							this.lastUpdateDate = new Date().toISOString();
							this.saveUpdateDate();
						}
						
						uni.showToast({
							title: this.isPublished ? '信息已发布' : '信息已隐藏',
							icon: 'success',
							duration: 1500
						});
					} else {
						// 更新失败，恢复开关状态
						this.isPublished = !newValue;
					}
				} catch (error) {
					console.error('更新状态失败:', error);
					// 更新失败，恢复开关状态
					this.isPublished = !newValue;
					uni.showToast({
						title: '更新失败，请重试',
						icon: 'none',
						duration: 1500
					});
				} finally {
					this.updating = false;
					uni.hideLoading();
				}
			},
			// 调用后端接口更新家教信息状态
			async updateTutorStatus() {
				return new Promise((resolve, reject) => {
					// 获取token
					const token = uni.getStorageSync('token');
					if (!token) {
						uni.$showMessage('请先登录');
						reject(new Error('未登录'));
						return;
					}
					
					uni.request({
						url: 'http://localhost:8080/tutor/updateStatus',
						method: 'POST',
						header: {
							'Authorization': token,
							'Content-Type': 'application/json'
						},
						success: (res) => {
							console.log('更新状态响应:', res);
							
							if (res.statusCode === 200) {
								if (res.data.code === 200) {
									// 更新成功
									const tutorInfo = res.data.data;
									console.log('更新状态成功:', tutorInfo);
									resolve(true);
								} else {
									console.error('更新状态失败:', res.data.message);
									uni.$showMessage(res.data.message || '更新状态失败');
									reject(new Error(res.data.message || '更新状态失败'));
								}
							} else {
								console.error('请求失败，状态码:', res.statusCode);
								uni.$showMessage(`请求失败，状态码: ${res.statusCode}`);
								reject(new Error(`请求失败，状态码: ${res.statusCode}`));
							}
						},
						fail: (err) => {
							console.error('更新状态请求失败:', err);
							uni.$showMessage('网络错误，请稍后重试');
							reject(err);
						}
					});
				});
			},
			// 处理更新按钮点击
			handleUpdateClick(e) {
				// 阻止事件冒泡
				e.stopPropagation && e.stopPropagation();
				
				if (this.isUpdateDisabled) {
					uni.showModal({
						title: '提示',
						content: '每天只能更新一次，请明天再试',
						showCancel: false
					});
					return;
				}
				
				// 更新日期
				this.lastUpdateDate = new Date().toISOString();
				console.log('更新日期:', this.lastUpdateDate);
				
				// 保存到本地存储
				this.saveUpdateDate();
				
				uni.showToast({
					title: '更新成功',
					icon: 'success',
					duration: 1500
				});
			},
			// 加载家教信息状态
			async loadTutorInfo() {
				try {
					const token = uni.getStorageSync('token');
					if (!token) {
						console.log('未登录，跳过加载家教信息');
						return;
					}
					
					const res = await new Promise((resolve, reject) => {
						uni.request({
							url: 'http://localhost:8080/tutor/getInfo',
							method: 'GET',
							header: {
								'Authorization': token
							},
							success: resolve,
							fail: reject
						});
					});
					
					if (res.statusCode === 200 && res.data.code === 200) {
						const tutorInfo = res.data.data;
						// 根据状态设置发布状态：2-有效，3-已关闭
						this.isPublished = tutorInfo.status === 2;
						this.lastUpdateDate = tutorInfo.updateTime;
						console.log('加载家教信息成功:', tutorInfo);
					} else {
						console.log('获取家教信息失败:', res.data.message);
					}
				} catch (error) {
					console.error('加载家教信息失败:', error);
				}
			},
			// 保存发布状态到本地存储
			savePublishStatus() {
				try {
					uni.setStorageSync('tutor_publish_status', this.isPublished);
				} catch (e) {
					console.error('保存发布状态失败:', e);
				}
			},
			// 从本地存储加载发布状态
			loadPublishStatus() {
				try {
					const status = uni.getStorageSync('tutor_publish_status');
					if (status !== '') {
						this.isPublished = status;
					}
				} catch (e) {
					console.error('加载发布状态失败:', e);
				}
			},
			// 保存更新日期到本地存储
			saveUpdateDate() {
				try {
					uni.setStorageSync('tutor_last_update', this.lastUpdateDate);
				} catch (e) {
					console.error('保存更新日期失败:', e);
				}
			},
			// 从本地存储加载更新日期
			loadUpdateDate() {
				try {
					const date = uni.getStorageSync('tutor_last_update');
					if (date) {
						this.lastUpdateDate = date;
					}
				} catch (e) {
					console.error('加载更新日期失败:', e);
				}
			},
			// 格式化日期显示
			formatDate(dateString) {
				if (!dateString) return '';
				
				const date = new Date(dateString);
				const year = date.getFullYear();
				const month = String(date.getMonth() + 1).padStart(2, '0');
				const day = String(date.getDate()).padStart(2, '0');
				
				return `${year}-${month}-${day}`;
			}
		},
		onLoad() {
			// 页面加载时，从本地存储获取之前的状态
			this.loadPublishStatus();
			this.loadUpdateDate();
			// 从服务器加载家教信息
			this.loadTutorInfo();
		},
		onShow() {
			// 页面显示时也重新加载，确保数据最新
			this.loadPublishStatus();
			this.loadUpdateDate();
			// 从服务器加载家教信息
			this.loadTutorInfo();
		}
	};
</script>

<style lang="scss">
	/* 整体容器 */
	.container {
		background-color: #f5f5f5;
		min-height: 100vh;
	}

	/* 提示信息 */
	.tip-container {
		padding: 20rpx 30rpx;
	}

	.tip-text {
		font-size: 32rpx;
		color: #333;
	}

	/* 卡片容器 */
	.card-container {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 20rpx;
		margin: 20rpx 20rpx;
	}

	.card-item {
		margin-bottom: 20rpx;
	}

	.card-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.card-title {
		font-size: 32rpx;
		color: #ff8c00;
	}

	.forward-icon {
		font-size: 32rpx;
		color: #999;
	}

	.card-divider {
		height: 1rpx;
		background-color: #f0f0f0;
		margin: 20rpx 0;
	}

	/* 切换开关 */
	.toggle-container {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.toggle-title {
		font-size: 32rpx;
		color: #333;
	}

	.toggle-switch {
		transform: scale(0.8);
	}

	.toggle-desc {
		font-size: 24rpx;
		color: #999;
		margin-top: 10rpx;
	}

	/* 更新按钮 */
	.update-container {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.update-title {
		font-size: 32rpx;
		color: #333;
	}

	.update-btn {
		width: 200rpx;
		height: 80rpx;
		background-color: #00c853;
		color: white;
		border: none;
		border-radius: 40rpx;
		padding: 15rpx 0;
		font-size: 28rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		
		&:disabled {
			background-color: #cccccc;
			color: #666666;
		}
	}

	.update-desc {
		font-size: 24rpx;
		color: #999;
		margin-top: 10rpx;
	}

	/* 认证信息 */
	.certification-info {
		display: flex;
		align-items: flex-start;
		margin-top: 20rpx;
	}

	.certification-icon {
		width: 60rpx;
		height: 40rpx;
		margin-right: 15rpx;
	}

	.certification-text {
		font-size: 24rpx;
		color: #666;
		line-height: 1.5;
	}
</style>