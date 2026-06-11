<template>
	<view class="container">
		<!-- 认证状态显示 -->
		<view class="status-container" v-if="currentVerifyStatus">
			<view class="status-content" :class="getStatusClass(currentVerifyStatus)">
				<image class="status-icon" :src="getStatusIcon(currentVerifyStatus)"></image>
				<text class="status-text">{{ getStatusText(currentVerifyStatus) }}</text>
				<text class="status-desc" v-if="currentVerifyStatus === 'REJECTED' && rejectReason">
					{{ rejectReason }}
				</text>
			</view>
		</view>

		<!-- 提示信息 -->
		<view class="tip-container">
			<text class="tip-text">这些信息仅用于认证，会严格保密，不会公示</text>
		</view>

		<!-- 真实姓名 -->
		<view class="section-title">真实姓名</view>
		<view class="form-item">
			<input class="name-input" placeholder="请输入您的真实姓名" v-model="realName" 
				   :disabled="isFormDisabled" />
		</view>

		<!-- 身份证上传 -->
		<view class="upload-container">
			<view class="upload-item">
				<view class="thumbnail-container" @click="chooseAndUploadImage('idCardFront')" 
					  :class="{ disabled: isFormDisabled }">
					<view v-if="!idCardFrontUrl" class="upload-box">
						<image class="camera-icon" src="/static/fonts/camera_icon.png"></image>
						<text class="upload-text">上传身份证正面</text>
						<text v-if="uploadStatus.idCardFront === 'uploading'" class="upload-status">上传中...</text>
					</view>
					<image v-else class="thumbnail-img" :src="idCardFrontUrl" mode="aspectFill"></image>
					<view v-if="idCardFrontUrl" class="delete-btn" @click.stop="deleteImage('idCardFront')" 
						  v-show="!isFormDisabled">
						<text class="delete-text">×</text>
					</view>
				</view>
				<view class="status-icon" v-if="idCardFrontUrl">
					<image class="status-img"
						:src="uploadStatus.idCardFront === 'success' ? '/static/fonts/check_icon.png' : '/static/fonts/close_icon.png'">
					</image>
				</view>
			</view>

			<view class="upload-item">
				<view class="thumbnail-container" @click="chooseAndUploadImage('idCardBack')" 
					  :class="{ disabled: isFormDisabled }">
					<view v-if="!idCardBackUrl" class="upload-box">
						<image class="camera-icon" src="/static/fonts/camera_icon.png"></image>
						<text class="upload-text">上传身份证背面</text>
						<text v-if="uploadStatus.idCardBack === 'uploading'" class="upload-status">上传中...</text>
					</view>
					<image v-else class="thumbnail-img" :src="idCardBackUrl" mode="aspectFill"></image>
					<view v-if="idCardBackUrl" class="delete-btn" @click.stop="deleteImage('idCardBack')" 
						  v-show="!isFormDisabled">
						<text class="delete-text">×</text>
					</view>
				</view>
				<view class="status-icon" v-if="idCardBackUrl">
					<image class="status-img"
						:src="uploadStatus.idCardBack === 'success' ? '/static/fonts/check_icon.png' : '/static/fonts/close_icon.png'">
					</image>
				</view>
			</view>
		</view>

		<!-- 学生证/学位证上传 -->
		<view class="upload-container">
			<view class="upload-item">
				<view class="thumbnail-container" @click="chooseAndUploadImage('studentCardPhoto')" 
					  :class="{ disabled: isFormDisabled }">
					<view v-if="!studentCardPhotoUrl" class="upload-box">
						<image class="camera-icon" src="/static/fonts/camera_icon.png"></image>
						<text class="upload-text">上传学生证/学位证</text>
						<text v-if="uploadStatus.studentCardPhoto === 'uploading'" class="upload-status">上传中...</text>
					</view>
					<image v-else class="thumbnail-img" :src="studentCardPhotoUrl" mode="aspectFill"></image>
					<view v-if="studentCardPhotoUrl" class="delete-btn" @click.stop="deleteImage('studentCardPhoto')" 
						  v-show="!isFormDisabled">
						<text class="delete-text">×</text>
					</view>
				</view>
				<view class="status-icon" v-if="studentCardPhotoUrl">
					<image class="status-img"
						:src="uploadStatus.studentCardPhoto === 'success' ? '/static/fonts/check_icon.png' : '/static/fonts/close_icon.png'">
					</image>
				</view>
			</view>

			<view class="upload-item">
				<view class="thumbnail-container" @click="chooseAndUploadImage('teacherCertPhoto')" 
					  :class="{ disabled: isFormDisabled }">
					<view v-if="!teacherCertPhotoUrl" class="upload-box">
						<image class="camera-icon" src="/static/fonts/camera_icon.png"></image>
						<text class="upload-text">上传教师证</text>
						<text v-if="uploadStatus.teacherCertPhoto === 'uploading'" class="upload-status">上传中...</text>
					</view>
					<image v-else class="thumbnail-img" :src="teacherCertPhotoUrl" mode="aspectFill"></image>
					<view v-if="teacherCertPhotoUrl" class="delete-btn" @click.stop="deleteImage('teacherCertPhoto')" 
						  v-show="!isFormDisabled">
						<text class="delete-text">×</text>
					</view>
				</view>
				<view class="status-icon" v-if="teacherCertPhotoUrl">
					<image class="status-img"
						:src="uploadStatus.teacherCertPhoto === 'success' ? '/static/fonts/check_icon.png' : '/static/fonts/close_icon.png'">
					</image>
				</view>
			</view>
		</view>

		<!-- 提交认证按钮 -->
		<view class="submit-btn-container" v-if="showSubmitButton">
			<button class="submit-btn" :disabled="!canSubmit || isSubmitting" @click="submitCertification">
				{{ isSubmitting ? '提交中...' : getSubmitButtonText() }}
			</button>
		</view>

		<!-- 认证须知 -->
		<view class="certification-tips">
			<view class="tip-item">• 信息仅用于认证，会严格保密，不会公示；</view>
			<view class="tip-item">• 您可以只提交某一个证件认证；</view>
			<view class="tip-item">• 学生证教师证请上传内页而不是封皮；</view>
			<view class="tip-item">• 身份证必须正面背面一起提交。</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				realName: '', // 真实姓名
				// 图片OSS URL（从上传接口返回）
				idCardFrontUrl: '',
				idCardBackUrl: '',
				studentCardPhotoUrl: '',
				teacherCertPhotoUrl: '',
				// 上传状态：'idle', 'uploading', 'success', 'error'
				uploadStatus: {
					idCardFront: 'idle',
					idCardBack: 'idle',
					studentCardPhoto: 'idle',
					teacherCertPhoto: 'idle'
				},
				// 临时文件路径（用于重新上传时的预览）
				tempFilePaths: {
					idCardFront: '',
					idCardBack: '',
					studentCardPhoto: '',
					teacherCertPhoto: ''
				},
				// 认证状态
				currentVerifyStatus: '', // PENDING, APPROVED, REJECTED
				rejectReason: '',
				// 提交状态
				isSubmitting: false,
				token: '',
				// 是否正在加载认证信息
				isLoadingVerification: false
			};
		},
		computed: {
			// 检查是否可以提交
			canSubmit() {
				return this.realName &&
					this.idCardFrontUrl &&
					this.idCardBackUrl &&
					this.uploadStatus.idCardFront === 'success' &&
					this.uploadStatus.idCardBack === 'success';
			},
			// 表单是否禁用（审核中或已通过时禁用）
			isFormDisabled() {
				return this.currentVerifyStatus === 'PENDING' || this.currentVerifyStatus === 'APPROVED';
			},
			// 是否显示提交按钮
			showSubmitButton() {
				return !this.currentVerifyStatus || this.currentVerifyStatus === 'REJECTED';
			}
		},
		onLoad() {
			// 从缓存获取token
			this.token = uni.getStorageSync('token') || '';
			if (!this.token) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				});
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/login/login'
					});
				}, 1500);
				return;
			}

			// 加载认证信息
			this.loadVerificationInfo();
		},
		onShow() {
			// 页面显示时重新加载认证信息（用于从其他页面返回时更新状态）
			if (this.token) {
				this.loadVerificationInfo();
			}
		},
		methods: {
			// 加载认证信息
			async loadVerificationInfo() {
				this.isLoadingVerification = true;
				try {
					const verificationInfo = await this.getVerificationInfo();
					if (verificationInfo) {
						// 填充认证信息到表单
						this.fillVerificationForm(verificationInfo);
					} else {
						// 没有认证信息，加载本地缓存
						this.loadSavedData();
					}
				} catch (error) {
					console.error('加载认证信息失败:', error);
					// 加载失败时使用本地缓存
					this.loadSavedData();
				} finally {
					this.isLoadingVerification = false;
				}
			},

			// 获取认证信息
			getVerificationInfo() {
				return new Promise((resolve, reject) => {
					uni.request({
						url: `http://localhost:8080/tutor/verify/get`,
						method: 'GET',
						header: {
							'Authorization': this.token
						},
						success: (res) => {
							if (res.data.code === 200 && res.data.data) {
								resolve(res.data.data);
							} else {
								resolve(null); // 没有认证信息
							}
						},
						fail: (err) => {
							reject(err);
						}
					});
				});
			},

			// 填充认证信息到表单
			fillVerificationForm(verificationInfo) {
				this.realName = verificationInfo.realName || '';
				this.idCardFrontUrl = verificationInfo.idCardFront || '';
				this.idCardBackUrl = verificationInfo.idCardBack || '';
				this.studentCardPhotoUrl = verificationInfo.studentCardPhoto || '';
				this.teacherCertPhotoUrl = verificationInfo.teacherCertPhoto || '';
				this.currentVerifyStatus = verificationInfo.verifyStatus || '';
				this.rejectReason = verificationInfo.rejectReason || '';

				// 更新上传状态
				if (this.idCardFrontUrl) this.uploadStatus.idCardFront = 'success';
				if (this.idCardBackUrl) this.uploadStatus.idCardBack = 'success';
				if (this.studentCardPhotoUrl) this.uploadStatus.studentCardPhoto = 'success';
				if (this.teacherCertPhotoUrl) this.uploadStatus.teacherCertPhoto = 'success';
			},

			// 选择并上传图片
			chooseAndUploadImage(type) {
				if (this.isFormDisabled) {
					uni.showToast({
						title: '当前状态不可修改',
						icon: 'none'
					});
					return;
				}

				const that = this;
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: function(res) {
						const tempFilePath = res.tempFilePaths[0];
						// 保存临时路径用于预览
						that.tempFilePaths[type] = tempFilePath;
						// 立即显示预览
						that[`${type}Url`] = tempFilePath;
						that.uploadStatus[type] = 'uploading';

						// 上传图片到服务器
						that.uploadImage(type, tempFilePath);
					},
					fail: function(err) {
						console.error('选择图片失败:', err);
						uni.showToast({
							title: '选择图片失败',
							icon: 'none'
						});
					}
				});
			},

			// 上传单张图片到服务器
			uploadImage(type, filePath) {
				uni.uploadFile({
					url: `http://localhost:8080/tutor/upload`,
					filePath: filePath,
					name: 'image',
					header: {
						'Authorization': this.token
					},
					success: (uploadRes) => {
						try {
							const res = JSON.parse(uploadRes.data);
							if (res.code === 200) {
								// 上传成功，保存返回的OSS URL
								this[`${type}Url`] = res.data;
								this.uploadStatus[type] = 'success';
								// 清除临时路径
								this.tempFilePaths[type] = '';

								// 保存到本地缓存
								this.saveToStorage(type, res.data);

								uni.showToast({
									title: '上传成功',
									icon: 'success'
								});
							} else {
								throw new Error(res.message || '上传失败');
							}
						} catch (e) {
							console.error('上传失败:', e);
							this.handleUploadError(type, e.message);
						}
					},
					fail: (err) => {
						console.error('上传失败:', err);
						this.handleUploadError(type, '网络错误，请重试');
					}
				});
			},

			// 删除图片
			deleteImage(type) {
				if (this.isFormDisabled) {
					return;
				}
				
				this[`${type}Url`] = '';
				this.uploadStatus[type] = 'idle';
				this.tempFilePaths[type] = '';
				
				// 从本地缓存中删除
				try {
					const dataKey = `certification_${type}`;
					uni.removeStorageSync(dataKey);
				} catch (e) {
					console.error('删除缓存失败:', e);
				}
				
				uni.showToast({
					title: '已删除',
					icon: 'success'
				});
			},

			// 处理上传错误
			handleUploadError(type, message) {
				this.uploadStatus[type] = 'error';
				// 如果上传失败，恢复为之前的URL或清空
				if (this.tempFilePaths[type]) {
					// 有临时路径，说明是新上传的图片，上传失败应该清空
					this[`${type}Url`] = '';
					this.tempFilePaths[type] = '';
				} else {
					// 没有临时路径，可能是重新上传已有的图片，保持原URL不变
					// 这里不需要改变URL，只改变状态
				}

				uni.showToast({
					title: message,
					icon: 'none',
					duration: 3000
				});
			},

			// 保存数据到本地缓存
			saveToStorage(type, url) {
				try {
					const dataKey = `certification_${type}`;
					uni.setStorageSync(dataKey, url);

					// 同时保存真实姓名
					if (this.realName) {
						uni.setStorageSync('certification_realName', this.realName);
					}
				} catch (e) {
					console.error('保存数据到缓存失败:', e);
				}
			},

			// 加载已保存的数据
			loadSavedData() {
				const types = ['idCardFront', 'idCardBack', 'studentCardPhoto', 'teacherCertPhoto'];
				types.forEach(type => {
					try {
						const dataKey = `certification_${type}`;
						const savedUrl = uni.getStorageSync(dataKey);
						if (savedUrl) {
							this[`${type}Url`] = savedUrl;
							this.uploadStatus[type] = 'success';
						}
					} catch (e) {
						console.error(`加载数据 ${type} 失败:`, e);
					}
				});

				// 加载真实姓名
				try {
					const savedName = uni.getStorageSync('certification_realName');
					if (savedName) {
						this.realName = savedName;
					}
				} catch (e) {
					console.error('加载真实姓名失败:', e);
				}
			},

			// 提交认证
			async submitCertification() {
				if (!this.canSubmit) {
					uni.showToast({
						title: '请完善必填信息',
						icon: 'none'
					});
					return;
				}

				this.isSubmitting = true;
				uni.showLoading({
					title: '提交中...',
					mask: true
				});

				try {
					// 调用认证接口
					await this.submitVerification();

					uni.hideLoading();
					uni.showToast({
						title: '提交认证成功，等待审核',
						icon: 'success',
						duration: 2000
					});

					// 清空缓存
					this.clearStorage();

					// 重新加载认证信息
					setTimeout(() => {
						this.loadVerificationInfo();
					}, 1500);

				} catch (error) {
					uni.hideLoading();
					console.error('提交认证失败:', error);
					uni.showToast({
						title: error.message || '提交失败，请重试',
						icon: 'none',
						duration: 3000
					});
				} finally {
					this.isSubmitting = false;
				}
			},

			// 提交认证信息
			submitVerification() {
				return new Promise((resolve, reject) => {
					// 构造请求数据
					const requestData = {
						realName: this.realName,
						idCardFrontUrl: this.idCardFrontUrl,
						idCardBackUrl: this.idCardBackUrl,
						studentCardPhotoUrl: this.studentCardPhotoUrl || '',
						teacherCertPhotoUrl: this.teacherCertPhotoUrl || ''
					};

					uni.request({
						url: `http://localhost:8080/tutor/verify`,
						method: 'POST',
						data: requestData,
						header: {
							'Authorization': this.token,
							'Content-Type': 'application/json'
						},
						success: (res) => {
							if (res.data.code === 200) {
								resolve(res.data.data);
							} else {
								reject(new Error(res.data.message || '认证失败'));
							}
						},
						fail: (err) => {
							reject(new Error('网络错误，请检查网络连接'));
						}
					});
				});
			},

			// 清空缓存
			clearStorage() {
				const types = ['idCardFront', 'idCardBack', 'studentCardPhoto', 'teacherCertPhoto', 'realName'];
				types.forEach(type => {
					try {
						const key = type === 'realName' ? 'certification_realName' : `certification_${type}`;
						uni.removeStorageSync(key);
					} catch (e) {
						console.error(`清除缓存 ${type} 失败:`, e);
					}
				});
			},

			// 获取状态样式类
			getStatusClass(status) {
				switch (status) {
					case 'PENDING':
						return 'status-pending';
					case 'APPROVED':
						return 'status-approved';
					case 'REJECTED':
						return 'status-rejected';
					default:
						return '';
				}
			},

			// 获取状态图标
			getStatusIcon(status) {
				switch (status) {
					case 'PENDING':
						return '/static/fonts/pending_icon.png';
					case 'APPROVED':
						return '/static/fonts/check_icon.png';
					case 'REJECTED':
						return '/static/fonts/close_icon.png';
					default:
						return '';
				}
			},

			// 获取状态文本
			getStatusText(status) {
				switch (status) {
					case 'PENDING':
						return '审核中';
					case 'APPROVED':
						return '认证通过';
					case 'REJECTED':
						return '认证未通过';
					default:
						return '';
				}
			},

			// 获取提交按钮文本
			getSubmitButtonText() {
				if (this.currentVerifyStatus === 'REJECTED') {
					return '重新提交认证';
				}
				return '提交认证';
			}
		}
	};
</script>

<style lang="scss">
	/* 整体容器 */
	.container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding: 20rpx;
	}

	/* 认证状态容器 */
	.status-container {
		margin-bottom: 20rpx;
	}

	.status-content {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 30rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		text-align: center;
	}

	.status-pending {
		border-left: 8rpx solid #ffa726;
	}

	.status-approved {
		border-left: 8rpx solid #4caf50;
	}

	.status-rejected {
		border-left: 8rpx solid #f44336;
	}

	.status-icon {
		width: 60rpx;
		height: 60rpx;
		margin-bottom: 20rpx;
	}

	.status-text {
		font-size: 32rpx;
		font-weight: bold;
		margin-bottom: 10rpx;
	}

	.status-pending .status-text {
		color: #ffa726;
	}

	.status-approved .status-text {
		color: #4caf50;
	}

	.status-rejected .status-text {
		color: #f44336;
	}

	.status-desc {
		font-size: 26rpx;
		color: #666;
		margin-top: 10rpx;
	}

	/* 提示信息 */
	.tip-container {
		padding: 30rpx;
		background-color: #ffffff;
		margin-bottom: 20rpx;
		border-radius: 16rpx;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.tip-text {
		font-size: 28rpx;
		color: #333;
		text-align: center;
	}

	/* 真实姓名输入框 */
	.form-item {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 20rpx;
		margin-bottom: 20rpx;
	}

	.name-input {
		width: 100%;
		height: 80rpx;
		border-bottom: 1rpx solid #ccc;
		font-size: 28rpx;
		padding: 10rpx 0;
	}

	.name-input:disabled {
		background-color: #f9f9f9;
		color: #999;
	}

	/* 上传区域 */
	.upload-container {
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
		margin-bottom: 40rpx;
	}

	.upload-item {
		position: relative;
		width: 48%;
		margin-bottom: 20rpx;
	}

	.thumbnail-container {
		background-color: #ffffff;
		border: 1rpx dashed #ccc;
		border-radius: 16rpx;
		padding: 10rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		height: 180rpx;
		position: relative;
	}

	.thumbnail-container.disabled {
		background-color: #f9f9f9;
		opacity: 0.7;
	}

	.upload-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		width: 100%;
		height: 100%;
	}

	.camera-icon {
		width: 50rpx;
		height: 50rpx;
	}

	.upload-text {
		margin-top: 15rpx;
		color: #666;
		font-size: 24rpx;
		text-align: center;
	}

	.upload-status {
		margin-top: 10rpx;
		color: #007AFF;
		font-size: 22rpx;
	}

	/* 缩略图 */
	.thumbnail-img {
		width: 100%;
		height: 100%;
		object-fit: cover;
		border-radius: 12rpx;
	}

	/* 删除按钮 */
	.delete-btn {
		position: absolute;
		top: 5rpx;
		right: 5rpx;
		width: 40rpx;
		height: 40rpx;
		background-color: rgba(0, 0, 0, 0.6);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 10;
	}

	.delete-text {
		color: #fff;
		font-size: 24rpx;
		font-weight: bold;
		line-height: 1;
	}

	.status-icon {
		position: absolute;
		top: 10rpx;
		right: 10rpx;
	}

	.status-img {
		width: 36rpx;
		height: 36rpx;
	}

	/* 提交按钮 */
	.submit-btn-container {
		width: 100%;
		display: flex;
		justify-content: center;
		margin-top: 60rpx;
	}

	.submit-btn {
		width: 80%;
		height: 80rpx;
		background-color: #00c853;
		color: white;
		font-size: 32rpx;
		border: none;
		border-radius: 40rpx;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.submit-btn[disabled] {
		background-color: #cccccc;
		color: #999999;
	}

	/* 认证须知 */
	.certification-tips {
		margin-top: 60rpx;
		background-color: #ffffff;
		padding: 30rpx;
		border-radius: 16rpx;
	}

	.tip-item {
		margin-bottom: 15rpx;
		font-size: 28rpx;
		color: #333;
	}
</style>