<template>
	<view class="login-container">
		<!-- 顶部标题区域 -->
		<view class="header-section">
			<text class="main-title">学霸到家</text>
			<text class="sub-title">授权手机号快捷登录</text>
		</view>

		<!-- 登录表单区域 -->
		<view class="form-section">
			<!-- 手机号输入 -->
			<view class="input-group">
				<view class="input-item">
					<text class="input-label">手机号</text>
					<input class="phone-input" type="number" placeholder="请输入手机号码" v-model="phoneNumber" maxlength="11"
						@input="onPhoneInput" />
					<text class="clear-btn" @click="clearPhone" v-if="phoneNumber">×</text>
				</view>

				<!-- 验证码输入 -->
				<view class="input-item">
					<text class="input-label">验证码</text>
					<input class="code-input" type="number" placeholder="请输入验证码" v-model="verifyCode" maxlength="6"
						@input="onCodeInput" />
					<view class="code-btn-container">
						<button class="code-btn" :class="{ disabled: !canSendCode, counting: isCounting }"
							@click="sendVerifyCode" :disabled="!canSendCode || isCounting">
							<text v-if="isCounting">{{ countdown }}s后重新获取</text>
							<text v-else>获取验证码</text>
						</button>
					</view>
				</view>
			</view>

			<!-- 登录按钮 -->
			<button class="login-btn" :class="{ disabled: !canLogin, loading: loggingIn }" @click="handleLogin"
				:disabled="!canLogin || loggingIn">
				<text v-if="loggingIn" class="loading-text">登录中...</text>
				<text v-else class="btn-text">登录</text>
			</button>

			<!-- 提示信息 -->
			<view class="tips-section" v-if="tipsVisible">
				<text class="tip-text">{{ tipMessage }}</text>
			</view>
		</view>

		<!-- 协议区域 -->
		<view class="agreement-section">
			<view class="agreement-item" @click="toggleAgreement">
				<view class="checkbox" :class="{ checked: isAgreed }">
					<text class="checkmark" v-if="isAgreed">✓</text>
				</view>
				<text class="agreement-text">
					已阅读并同意
					<text class="link" @click.stop="showPrivacyPolicy">《隐私政策》</text>
					与
					<text class="link" @click.stop="showUserAgreement">《用户协议》</text>
				</text>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				phoneNumber: '',
				verifyCode: '',
				isAgreed: false,
				isCounting: false, // 是否正在倒计时
				countdown: 60, // 倒计时秒数
				countdownTimer: null, // 倒计时定时器
				loggingIn: false, // 是否正在登录
				tipsVisible: false, // 是否显示提示
				tipMessage: '' // 提示消息
			};
		},

		computed: {
			// 验证手机号格式
			isValidPhone() {
				const phoneReg = /^1[3-9]\d{9}$/;
				return phoneReg.test(this.phoneNumber);
			},

			// 是否可以发送验证码
			canSendCode() {
				return this.isValidPhone && !this.isCounting;
			},

			// 是否可以登录
			canLogin() {
				return this.isValidPhone &&
					this.verifyCode.length === 6 &&
					this.isAgreed &&
					!this.loggingIn;
			}
		},

		methods: {
			// 手机号输入处理
			onPhoneInput(e) {
				this.phoneNumber = e.detail.value;
				// 手机号变化时隐藏提示
				this.hideTips();
			},

			// 验证码输入处理
			onCodeInput(e) {
				this.verifyCode = e.detail.value;
				// 验证码变化时隐藏提示
				this.hideTips();
			},

			// 清空手机号
			clearPhone() {
				this.phoneNumber = '';
				this.hideTips();
			},

			// 显示提示
			showTips(message, type = 'info') {
				this.tipMessage = message;
				this.tipsVisible = true;

				// 3秒后自动隐藏提示
				setTimeout(() => {
					this.hideTips();
				}, 3000);
			},

			// 隐藏提示
			hideTips() {
				this.tipsVisible = false;
				this.tipMessage = '';
			},

			// 发送验证码
			async sendVerifyCode() {
				if (!this.canSendCode) {
					if (!this.isValidPhone) {
						this.showTips('请输入正确的手机号码', 'error');
					}
					return;
				}

				try {
					// 开始倒计时
					this.startCountdown();

					const {
						data: res
					} = await uni.$http.get(`/user/login/getCode?phone=${this.phoneNumber}`);

					console.log('验证码接口返回:', res);

					// 请求失败处理
					if (res.code !== 200) {
						// 403 表示验证码已发送或发送失败
						if (res.code === 403) {
							if (res.data) {
								this.showTips(`验证码已发送: ${res.data}`, 'success');
							} else {
								this.showTips(res.message || '验证码发送失败', 'error');
							}
						} else {
							this.showTips(res.message || '验证码发送失败', 'error');
						}
						// 发送失败时停止倒计时
						this.stopCountdown();
						return;
					}

					// 请求成功
					this.showTips('验证码已发送到您的手机', 'success');

				} catch (error) {
					console.error('验证码请求异常:', error);
					this.showTips('网络错误，请重试', 'error');
					// 发生异常时停止倒计时
					this.stopCountdown();
				}
			},

			// 开始倒计时
			startCountdown() {
				this.isCounting = true;
				this.countdown = 60;

				this.countdownTimer = setInterval(() => {
					this.countdown--;

					if (this.countdown <= 0) {
						this.stopCountdown();
					}
				}, 1000);
			},

			// 停止倒计时
			stopCountdown() {
				if (this.countdownTimer) {
					clearInterval(this.countdownTimer);
					this.countdownTimer = null;
				}
				this.isCounting = false;
				this.countdown = 60;
			},

			// 处理登录
			async handleLogin() {
				// 先检查所有条件
				if (!this.isValidPhone) {
					this.showTips('请输入正确的手机号', 'error');
					return;
				}

				if (this.verifyCode.length !== 6) {
					this.showTips('请输入6位验证码', 'error');
					return;
				}

				if (!this.isAgreed) {
					this.showTips('请先同意用户协议和隐私政策', 'error');
					return;
				}

				this.loggingIn = true;
				this.showTips('正在登录，请稍候...', 'info');

				try {
					// 方案1：使用查询字符串参数（GET风格）
					const {
						data: res
					} = await uni.$http.post(`/user/login?phone=${this.phoneNumber}&code=${this.verifyCode}`);

					// 方案2：尝试使用表单数据格式
					// const { data: res } = await uni.$http.post('/user/login', 
					//   `phone=${this.phoneNumber}&code=${this.verifyCode}`, 
					//   {
					//     header: {
					//       'Content-Type': 'application/x-www-form-urlencoded'
					//     }
					//   }
					// );

					// 方案3：尝试使用JSON格式
					// const { data: res } = await uni.$http.post('/user/login', {
					//   phone: this.phoneNumber,
					//   code: this.verifyCode
					// });

					console.log('登录接口返回:', res);

					// 请求失败
					if (res.code !== 200) {
						this.showTips(res.message || '登录失败', 'error');
						this.loggingIn = false;
						return;
					}

					// 请求成功
					this.showTips('登录成功', 'success');

					// 存储用户信息
					const userInfo = res.data;
					uni.setStorageSync('userInfo', userInfo);

					// 如果返回的userInfo中有token，也存储起来
					if (userInfo.token) {
						uni.setStorageSync('token', userInfo.token);
					}

					// 跳转到首页
					setTimeout(() => {
						uni.switchTab({
							url: '/pages/my/my'
						});
					}, 1500);

				} catch (error) {
					console.error('登录请求异常:', error);
					this.showTips('网络错误，请重试', 'error');
					this.loggingIn = false;
				}
			},

			// 切换协议同意状态
			toggleAgreement() {
				this.isAgreed = !this.isAgreed;
				if (this.isAgreed) {
					this.hideTips();
				}
			},

			// 显示隐私政策
			showPrivacyPolicy() {
				uni.showModal({
					title: '隐私政策',
					content: '欢迎使用学霸到家！我们非常重视您的隐私保护。本隐私政策说明了我们如何收集、使用、存储和共享您的个人信息。',
					showCancel: false,
					confirmText: '我知道了'
				});
			},

			// 显示用户协议
			showUserAgreement() {
				uni.showModal({
					title: '用户协议',
					content: '欢迎使用学霸到家服务！请您在使用前仔细阅读本协议。',
					showCancel: false,
					confirmText: '我知道了'
				});
			}
		},

		// 页面卸载时清理定时器
		onUnload() {
			this.stopCountdown();
		}
	};
</script>

<style lang="scss" scoped>
	.login-container {
		min-height: 100vh;
		background: linear-gradient(135deg, #00c853 0%, #4caf50 100%);
		display: flex;
		flex-direction: column;
		padding: 0 60rpx;
	}

	/* 头部区域 */
	.header-section {
		padding-top: 120rpx;
		padding-bottom: 80rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.main-title {
		font-size: 64rpx;
		font-weight: bold;
		color: white;
		margin-bottom: 20rpx;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
	}

	.sub-title {
		font-size: 36rpx;
		color: rgba(255, 255, 255, 0.9);
	}

	/* 表单区域 */
	.form-section {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.input-group {
		background-color: white;
		border-radius: 20rpx;
		padding: 0 30rpx;
		margin-bottom: 40rpx;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.1);
	}

	.input-item {
		display: flex;
		align-items: center;
		padding: 40rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
		position: relative;

		&:last-child {
			border-bottom: none;
		}
	}

	.input-label {
		width: 120rpx;
		font-size: 32rpx;
		color: #333;
		font-weight: 500;
	}

	.phone-input,
	.code-input {
		flex: 1;
		font-size: 32rpx;
		color: #333;
		height: 48rpx;
		padding-right: 200rpx;
		/* 为验证码按钮留出空间 */
	}

	.clear-btn {
		position: absolute;
		right: 0;
		font-size: 40rpx;
		color: #999;
		padding: 0 20rpx;
		line-height: 1;
	}

	/* 验证码按钮容器 */
	.code-btn-container {
		position: absolute;
		right: 0;
		top: 50%;
		transform: translateY(-50%);
		z-index: 10;
		/* 确保按钮在最上层 */
	}

	/* 验证码按钮样式 */
	.code-btn {
		background-color: #00c853;
		color: white;
		padding: 12rpx 24rpx;
		border-radius: 24rpx;
		font-size: 24rpx;
		border: none;
		line-height: 1;
		margin: 0;
		min-width: 180rpx;
		/* 确保按钮有足够宽度 */

		/* 移除按钮默认样式 */
		&::after {
			display: none;
		}

		&.disabled {
			background-color: #cccccc;
			color: #999999;
		}

		&.counting {
			background-color: #999;
			color: white;
		}
	}

	/* 登录按钮 */
	.login-btn {
		width: 100%;
		height: 96rpx;
		background-color: white;
		border-radius: 48rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		margin-bottom: 40rpx;
		border: none;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);

		/* 移除按钮默认样式 */
		&::after {
			display: none;
		}

		.btn-text {
			font-size: 32rpx;
			font-weight: bold;
			color: #00c853;
		}

		&.disabled {
			background-color: rgba(255, 255, 255, 0.6);

			.btn-text {
				color: #999;
			}
		}

		&.loading {
			background-color: rgba(255, 255, 255, 0.6);

			.loading-text {
				color: #999;
			}
		}
	}

	/* 提示信息区域 */
	.tips-section {
		background-color: rgba(255, 255, 255, 0.9);
		border-radius: 12rpx;
		padding: 20rpx;
		margin-top: 20rpx;
		text-align: center;
	}

	.tip-text {
		font-size: 26rpx;
		color: #333;
	}

	/* 协议区域 */
	.agreement-section {
		position: fixed;
		bottom: 60rpx;
		left: 0;
		right: 0;
		display: flex;
		justify-content: center;
		padding: 0 60rpx;
	}

	.agreement-item {
		display: flex;
		align-items: flex-start;
		max-width: 500rpx;
	}

	.checkbox {
		width: 32rpx;
		height: 32rpx;
		border: 2rpx solid white;
		border-radius: 6rpx;
		margin-right: 16rpx;
		margin-top: 4rpx;
		display: flex;
		justify-content: center;
		align-items: center;

		&.checked {
			background-color: white;

			.checkmark {
				color: #00c853;
				font-size: 24rpx;
				font-weight: bold;
			}
		}
	}

	.agreement-text {
		font-size: 24rpx;
		color: white;
		line-height: 1.5;
	}

	.link {
		color: #fff8c4;
	}
</style>