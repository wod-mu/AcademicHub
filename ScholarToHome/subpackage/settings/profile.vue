<template>
	<view class="profile-container">

		<!-- 内容区域 -->
		<view class="content">
			<!-- 头像 -->
			<view class="profile-item" @click="changeAvatar">
				<text class="item-label">头像</text>
				<view class="item-right">
					<image class="avatar" :src="userInfo.avatarUrl || '/static/tab_icons/mine.png'"></image>
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 昵称 -->
			<view class="profile-item" @click="changeNickname">
				<text class="item-label">昵称</text>
				<view class="item-right">
					<text class="item-value">{{ userInfo.nickname || '未设置' }}</text>
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 性别 -->
			<view class="profile-item" @click="changeGender">
				<text class="item-label">性别</text>
				<view class="item-right">
					<text class="item-value">{{ genderText }}</text>
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 身份 -->
			<view class="profile-item" @click="changeIdentity">
				<text class="item-label">我是</text>
				<view class="item-right">
					<text class="item-value">{{ identityText }}</text>
					<text class="arrow">></text>
				</view>
			</view>

			<!-- 个人简介 -->
			<view class="profile-intro">
				<text class="intro-label">个人简介</text>
				<textarea class="intro-textarea" placeholder="请输入" v-model="userInfo.description" maxlength="1024"
					@input="onIntroInput" />
				<view class="word-count">{{ introLength }}/1024</view>
			</view>
		</view>

		<!-- 确定按钮 -->
		<view class="footer">
			<button class="confirm-btn" @click="saveProfile">确定</button>
		</view>

		<!-- 修改昵称弹窗 -->
		<uni-popup ref="nicknamePopup" type="center" background-color="#fff">
			<view class="popup-content">
				<text class="popup-title">修改昵称</text>
				<input class="popup-input" type="text" placeholder="请输入昵称" v-model="tempNickname" maxlength="20" />
				<view class="popup-buttons">
					<button class="popup-cancel" @click="closeNicknamePopup">取消</button>
					<button class="popup-confirm" @click="confirmNickname">确定</button>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				userInfo: {
					nickname: '',
					avatarUrl: '',
					gender: 0, // 1:男, 2:女, 0:保密
					userType: 'PARENT', // PARENT:家长, TEACHER:老师
					description: ''
				},
				tempNickname: '',
				introLength: 0,
				token: '',
				hasChanges: false // 标记是否有未保存的更改
			};
		},

		computed: {
			genderText() {
				const genderMap = {
					0: '保密',
					1: '男',
					2: '女'
				};
				return genderMap[this.userInfo.gender] || '保密';
			},

			identityText() {
				const identityMap = {
					'PARENT': '家长',
					'TEACHER': '老师'
				};
				return identityMap[this.userInfo.userType] || '家长';
			}
		},

		onLoad() {
			this.loadToken();
			this.loadUserInfo();
		},

		onUnload() {
			// 页面卸载时提示未保存的更改
			if (this.hasChanges) {
				uni.showModal({
					title: '提示',
					content: '您有未保存的更改，是否放弃保存？',
					success: (res) => {
						if (res.confirm) {
							console.log('用户放弃保存');
						}
					}
				});
			}
		},

		methods: {
			// 加载token
			loadToken() {
				try {
					const token = uni.getStorageSync('token');
					if (token) {
						this.token = token;
						console.log('获取到token:', this.token);
					} else {
						console.error('未找到token');
						uni.showToast({
							title: '请先登录',
							icon: 'none'
						});
						setTimeout(() => {
							uni.navigateBack();
						}, 1500);
					}
				} catch (error) {
					console.error('获取token失败:', error);
				}
			},

			// 加载用户信息
			loadUserInfo() {
				try {
					const storedInfo = uni.getStorageSync('userInfo');
					console.log('从本地存储加载用户信息:', storedInfo);
					if (storedInfo) {
						this.userInfo = {
							...this.userInfo,
							...storedInfo
						};
						// 确保userType是字符串类型
						if (typeof this.userInfo.userType === 'number') {
							this.userInfo.userType = this.userInfo.userType === 1 ? 'PARENT' : 'TEACHER';
						}
					}
					this.introLength = this.userInfo.description ? this.userInfo.description.length : 0;
					console.log('最终用户信息:', this.userInfo);
				} catch (error) {
					console.error('加载用户信息失败:', error);
				}
			},

			// 更换头像
			changeAvatar() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const tempFilePaths = res.tempFilePaths;
						console.log('选择的图片路径:', tempFilePaths[0]);
						this.uploadAvatar(tempFilePaths[0]);
					},
					fail: (err) => {
						console.error('选择图片失败:', err);
					}
				});
			},

			// 上传头像到服务器
			uploadAvatar(filePath) {
				console.log('开始上传头像, token:', this.token);

				uni.showLoading({
					title: '上传中...'
				});

				uni.uploadFile({
					url: 'http://localhost:8080/user/updateAvatar',
					filePath: filePath,
					name: 'avatarImage',
					header: {
						'Authorization': this.token,
					},
					success: (res) => {
						uni.hideLoading();
						console.log('头像上传响应:', res);

						if (res.statusCode === 200) {
							try {
								const data = JSON.parse(res.data);
								console.log('头像上传响应数据:', data);

								if (data.code === 200) {
									// 更新用户信息中的头像
									this.userInfo.avatarUrl = data.data;
									// 立即保存到本地存储
									this.saveUserInfoToLocal();
									uni.showToast({
										title: '头像更新成功',
										icon: 'success'
									});
								} else {
									uni.showToast({
										title: data.message || '头像更新失败',
										icon: 'none'
									});
								}
							} catch (e) {
								console.error('解析响应数据失败:', e);
								uni.showToast({
									title: '响应数据格式错误',
									icon: 'none'
								});
							}
						} else {
							uni.showToast({
								title: `上传失败，状态码: ${res.statusCode}`,
								icon: 'none'
							});
						}
					},
					fail: (err) => {
						uni.hideLoading();
						console.error('上传头像失败:', err);
						uni.showToast({
							title: '上传失败，请检查网络',
							icon: 'none'
						});
					}
				});
			},

			// 修改昵称
			changeNickname() {
				this.tempNickname = this.userInfo.nickname;
				this.$refs.nicknamePopup.open();
			},

			// 关闭昵称弹窗
			closeNicknamePopup() {
				this.$refs.nicknamePopup.close();
			},

			// 确认昵称修改
			confirmNickname() {
				if (this.tempNickname.trim()) {
					this.userInfo.nickname = this.tempNickname.trim();
					// 不立即保存到本地，只标记有更改
					this.hasChanges = true;
					this.closeNicknamePopup();
				} else {
					uni.showToast({
						title: '昵称不能为空',
						icon: 'none'
					});
				}
			},

			// 修改性别
			changeGender() {
				uni.showActionSheet({
					itemList: ['保密', '男', '女'],
					success: (res) => {
						this.userInfo.gender = res.tapIndex;
						// 不立即保存到本地，只标记有更改
						this.hasChanges = true;
					},
					fail: (err) => {
						console.error('选择性别失败:', err);
					}
				});
			},

			// 修改身份
			changeIdentity() {
				uni.showActionSheet({
					itemList: ['家长', '老师'],
					success: (res) => {
						this.userInfo.userType = res.tapIndex === 0 ? 'PARENT' : 'TEACHER';
						// 不立即保存到本地，只标记有更改
						this.hasChanges = true;
					},
					fail: (err) => {
						console.error('选择身份失败:', err);
					}
				});
			},

			// 简介输入处理
			onIntroInput(e) {
				this.introLength = e.detail.value.length;
				// 不立即保存到本地，只标记有更改
				this.hasChanges = true;
			},

			// 保存用户信息到本地
			saveUserInfoToLocal() {
				try {
					uni.setStorageSync('userInfo', this.userInfo);
					console.log('用户信息已保存到本地:', this.userInfo);
				} catch (error) {
					console.error('保存用户信息到本地失败:', error);
				}
			},

			// 保存资料到服务器
			saveProfile() {
				if (!this.token) {
					uni.showToast({
						title: '请先登录',
						icon: 'none'
					});
					return;
				}

				// 如果没有更改，直接返回
				if (!this.hasChanges) {
					uni.showToast({
						title: '没有更改需要保存',
						icon: 'none'
					});
					return;
				}

				console.log('开始保存资料到服务器:', this.userInfo);
				console.log('使用的token:', this.token);

				uni.showLoading({
					title: '保存中...'
				});

				uni.request({
					url: 'http://localhost:8080/user/update',
					method: 'POST',
					header: {
						'Authorization': this.token,
						'Content-Type': 'application/x-www-form-urlencoded'
					},
					data: {
						nickname: this.userInfo.nickname || '',
						gender: this.userInfo.gender,
						userType: this.userInfo.userType,
						description: this.userInfo.description || ''
					},
					success: (res) => {
						uni.hideLoading();
						console.log('保存资料响应:', res);

						if (res.statusCode === 200) {
							if (res.data.code === 200) {
								// 更新本地存储的用户信息
								const updatedUserInfo = {
									...this.userInfo,
									...res.data.data
								};
								uni.setStorageSync('userInfo', updatedUserInfo);

								// 重置更改标记
								this.hasChanges = false;

								uni.showToast({
									title: '保存成功',
									icon: 'success'
								});

								setTimeout(() => {
									uni.navigateBack();
								}, 1500);
							} else {
								uni.showToast({
									title: res.data.message || '保存失败',
									icon: 'none'
								});
							}
						} else {
							uni.showToast({
								title: `请求失败，状态码: ${res.statusCode}`,
								icon: 'none'
							});
						}
					},
					fail: (err) => {
						uni.hideLoading();
						console.error('保存资料请求失败:', err);
						uni.showToast({
							title: '网络错误，保存失败',
							icon: 'none'
						});
					}
				});
			}
		}
	};
</script>

<style lang="scss" scoped>
	.profile-container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 120rpx;
		/* 为底部按钮留出空间 */
	}

	/* 内容区域 */
	.content {
		background-color: white;
		margin-top: 20rpx;
	}

	/* 个人信息项 */
	.profile-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;

		&:last-of-type {
			border-bottom: none;
		}

		&:active {
			background-color: #f8f8f8;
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

	.avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		margin-right: 20rpx;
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

	/* 个人简介区域 */
	.profile-intro {
		padding: 30rpx;
		border-top: 1rpx solid #f0f0f0;
	}

	.intro-label {
		font-size: 32rpx;
		color: #333;
		margin-bottom: 20rpx;
		display: block;
	}

	.intro-textarea {
		width: 100%;
		height: 200rpx;
		background-color: #f8f8f8;
		border-radius: 12rpx;
		padding: 20rpx;
		font-size: 28rpx;
		color: #333;
		box-sizing: border-box;
	}

	.word-count {
		text-align: right;
		font-size: 24rpx;
		color: #999;
		margin-top: 10rpx;
	}

	/* 底部确定按钮 */
	.footer {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 20rpx 30rpx;
		background-color: white;
		border-top: 1rpx solid #f0f0f0;
	}

	.confirm-btn {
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
	}

	/* 弹窗样式 */
	.popup-content {
		width: 600rpx;
		background-color: white;
		border-radius: 20rpx;
		padding: 40rpx;
		display: flex;
		flex-direction: column;
	}

	.popup-title {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
		text-align: center;
		margin-bottom: 30rpx;
	}

	.popup-input {
		width: 100%;
		height: 80rpx;
		background-color: #f8f8f8;
		border-radius: 12rpx;
		padding: 0 20rpx;
		font-size: 32rpx;
		color: #333;
		margin-bottom: 30rpx;
		box-sizing: border-box;
	}

	.popup-buttons {
		display: flex;
		justify-content: space-between;
	}

	.popup-cancel,
	.popup-confirm {
		width: 48%;
		height: 80rpx;
		border-radius: 40rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		font-size: 32rpx;
		border: none;
	}

	.popup-cancel {
		background-color: #f0f0f0;
		color: #666;
	}

	.popup-confirm {
		background-color: #00c853;
		color: white;
	}
</style>