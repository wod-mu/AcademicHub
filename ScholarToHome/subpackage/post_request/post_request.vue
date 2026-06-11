<template>
	<view class="container">
		<!-- 表单部分 -->
		<view class="form-container">
			<!-- 基本信息 -->
			<view class="form-section">
				<view class="section-title">基本信息</view>
				<view class="form-item">
					<text class="form-label">联系人</text>
					<input class="form-input" placeholder="必填，输入联系人" v-model="formData.name" />
				</view>
				<view class="form-item">
					<text class="form-label">联系电话</text>
					<input class="form-input" placeholder="选填，不填只能用消息联系" v-model="formData.phone" />
				</view>
			</view>

			<!-- 需求信息 -->
			<view class="form-section">
				<view class="section-title">需求信息</view>
				<view class="form-item" @click="navigateToSubjects">
					<text class="form-label">需求科目</text>
					<text class="form-value">{{ selectedSubject ? selectedSubject.name : '选择需求科目' }}</text>
					<view class="selected-count" v-if="selectedSubject">
						已选1门
					</view>
				</view>
				<view class="form-item">
					<text class="form-label">预算时薪</text>
					<view class="salary-container">
						<input class="salary-input" type="number" placeholder="0" v-model.number="formData.hourlyRate" />
						<text class="salary-unit">元/小时</text>
					</view>
				</view>
				<view class="form-item address-item">
					<text class="form-label">上门地址</text>
					<view class="address-container">
						<input class="address-input" placeholder="必填，便于教师看距离" v-model="formData.address" />
						<text class="location-btn" @click="openLocationSelection">
							选位置
							<image class="location-icon" src="/static/fonts/location-icon.png"></image>
						</text>
					</view>
				</view>
			</view>

			<!-- 教学内容和预期 -->
			<view class="form-section">
				<text class="section-title">教学内容和预期</text>
				<textarea class="form-textarea" placeholder="选填，尽量输入学科，例如：小学二年级英语补课；" 
					v-model="formData.requirements" />
			</view>

			<!-- 授课时间 -->
			<view class="form-section">
				<text class="section-title">授课时间</text>
				<textarea class="form-textarea" placeholder="选填，例如：期望周二下午5点到7点，可再议" 
					v-model="formData.teachingTime" />
			</view>
		</view>

		<!-- 发布按钮 -->
		<view class="publish-btn-container">
			<button class="publish-btn" :disabled="saving" @click="submitDemand">
				{{ saving ? '发布中...' : (demandId ? '更新需求' : '发布需求') }}
			</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				formData: {
					name: '', // 联系人
					phone: '', // 联系电话
					subjectId: null, // 需求科目ID
					hourlyRate: 0, // 预算时薪
					address: '', // 上门地址
					teachingTime: '', // 教授时间
					requirements: '' // 要求描述
				},
				selectedSubject: null, // 选中的单个科目
				saving: false, // 保存中状态
				demandId: null // 需求ID，用于判断是新增还是更新
			};
		},
		computed: {
			// 获取科目ID
			subjectId() {
				return this.selectedSubject ? this.selectedSubject.id : null;
			}
		},
		methods: {
			// 打开位置选择界面
			openLocationSelection() {
				const that = this;
				uni.chooseLocation({
					success: function(res) {
						that.formData.address = res.address;
					},
					fail: function(err) {
						console.error("选择位置失败:", err);
						uni.showToast({
							title: "选择位置失败",
							icon: "none"
						});
					}
				});
			},
			
			// 跳转到科目选择
			navigateToSubjects() {
				// 传递参数给科目选择页面，标识这是家长需求页面（单选）
				uni.navigateTo({
					url: '/subpackage/select_subject/select_subject?source=parent_demand&selection_mode=single'
				});
			},
			
			// 加载选中的科目
			loadSelectedSubject() {
				try {
					// 使用新的存储key：demandSelectedSubject（单个科目）
					const storedData = uni.getStorageSync('demandSelectedSubject');
					console.log('从存储加载的需求科目数据:', storedData);
					
					if (storedData) {
						// 处理不同的数据结构
						if (Array.isArray(storedData) && storedData.length > 0) {
							// 如果是数组，取第一个元素
							this.selectedSubject = storedData[0];
							this.formData.subjectId = storedData[0].id;
							console.log('处理后的科目:', this.selectedSubject);
						} else if (typeof storedData === 'object' && storedData.id) {
							// 如果是单个对象
							this.selectedSubject = storedData;
							this.formData.subjectId = storedData.id;
							console.log('处理后的科目:', this.selectedSubject);
						} else {
							console.warn('存储的数据格式不正确:', storedData);
							this.selectedSubject = null;
							this.formData.subjectId = null;
						}
					} else {
						this.selectedSubject = null;
						this.formData.subjectId = null;
					}
				} catch (e) {
					console.error('加载已选科目失败:', e);
					this.selectedSubject = null;
					this.formData.subjectId = null;
				}
			},
			
			// 获取需求信息
			async loadDemandInfo() {
				try {
					// 获取token
					const token = uni.getStorageSync('token');
					if (!token) {
						console.log('未登录，无法获取需求信息');
						return;
					}
					
					// 显示加载中
					uni.showLoading({
						title: '加载中...',
						mask: true
					});
					
					// 调用获取需求接口
					const res = await new Promise((resolve, reject) => {
						uni.request({
							url: 'http://localhost:8080/demand/get',
							method: 'POST',
							header: {
								'Authorization': token,
								'Content-Type': 'application/json'
							},
							success: (res) => {
								resolve(res);
							},
							fail: (err) => {
								reject(err);
							}
						});
					});
					
					console.log('获取需求响应:', res.data);
					
					if (res.statusCode === 200 && res.data.code === 200) {
						const demandVO = res.data.data;
						if (demandVO) {
							// 填充表单数据
							this.demandId = demandVO.id;
							this.formData.name = demandVO.name || '';
							this.formData.phone = demandVO.phone || '';
							this.formData.hourlyRate = demandVO.hourlyRate || 0;
							this.formData.address = demandVO.address || '';
							this.formData.teachingTime = demandVO.teachingTime || '';
							this.formData.requirements = demandVO.requirements || '';
							
							// 设置科目信息
							if (demandVO.subjectId) {
								this.selectedSubject = {
									id: demandVO.subjectId,
									name: demandVO.subjectName || `科目${demandVO.subjectId}`
								};
								this.formData.subjectId = demandVO.subjectId;
							}
							
							console.log('需求信息加载成功:', demandVO);
						} else {
							console.log('用户暂无需求信息');
						}
					} else {
						console.log('获取需求失败:', res.data.message);
					}
				} catch (error) {
					console.error('获取需求信息失败:', error);
				} finally {
					uni.hideLoading();
				}
			},
			
			// 验证表单
			validateForm() {
				if (!this.formData.name) {
					uni.$showMessage('请输入联系人姓名');
					return false;
				}
				
				if (this.formData.phone && !/^1[3-9]\d{9}$/.test(this.formData.phone)) {
					uni.$showMessage('请输入正确的手机号码');
					return false;
				}
				
				if (!this.subjectId) {
					uni.$showMessage('请选择需求科目');
					return false;
				}
				
				if (!this.formData.hourlyRate || this.formData.hourlyRate <= 0) {
					uni.$showMessage('请输入正确的预算时薪');
					return false;
				}
				
				if (!this.formData.address) {
					uni.$showMessage('请输入上门地址');
					return false;
				}
				
				return true;
			},
			
			// 提交需求
			async submitDemand() {
				if (!this.validateForm()) {
					return;
				}
				
				this.saving = true;
				
				try {
					// 构建请求数据
					const requestData = {
						name: this.formData.name,
						phone: this.formData.phone,
						subjectId: this.subjectId,
						hourlyRate: this.formData.hourlyRate,
						address: this.formData.address,
						teachingTime: this.formData.teachingTime,
						requirements: this.formData.requirements
					};
					
					console.log('发送的请求数据:', requestData);
					
					// 获取token
					const token = uni.getStorageSync('token');
					if (!token) {
						uni.$showMessage('请先登录');
						this.saving = false;
						return;
					}
					
					// 显示加载中
					uni.showLoading({
						title: this.demandId ? '更新中...' : '发布中...',
						mask: true
					});
					
					// 使用 uni.request 调用接口
					await new Promise((resolve, reject) => {
						uni.request({
							url: 'http://localhost:8080/demand/publish',
							method: 'POST',
							header: {
								'Authorization': token,
								'Content-Type': 'application/json'
							},
							data: requestData,
							success: (res) => {
								console.log('发布需求响应:', res.data);
								
								if (res.statusCode === 200) {
									if (res.data.code === 200) {
										// 发布成功后清除已选科目
										uni.removeStorageSync('demandSelectedSubject');
										uni.$showMessage(this.demandId ? '需求更新成功' : '需求发布成功');
										setTimeout(() => {
											uni.navigateBack({
												delta: 1
											});
										}, 1500);
										resolve(res.data);
									} else {
										uni.$showMessage(res.data.message || (this.demandId ? '更新失败' : '发布失败'));
										reject(new Error(res.data.message || (this.demandId ? '更新失败' : '发布失败')));
									}
								} else {
									uni.$showMessage(`请求失败，状态码: ${res.statusCode}`);
									reject(new Error(`请求失败，状态码: ${res.statusCode}`));
								}
							},
							fail: (err) => {
								console.error('发布需求请求失败:', err);
								uni.$showMessage('网络错误，请稍后重试');
								reject(err);
							},
							complete: () => {
								uni.hideLoading();
								this.saving = false;
							}
						});
					});
					
				} catch (error) {
					console.error('发布失败:', error);
					this.saving = false;
				}
			}
		},
		onLoad() {
			// 加载需求信息
			this.loadDemandInfo();
			// 加载选中的科目（优先级高于接口返回的科目）
			this.loadSelectedSubject();
		},
		onShow() {
			console.log('页面显示，重新加载科目数据');
			// 每次页面显示时重新加载本地存储的科目
			this.loadSelectedSubject();
		}
	};
</script>

<style lang="scss">
	/* 整体容器 */
	.container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 120rpx; /* 为底部按钮留出空间 */
	}

	/* 表单部分 */
	.form-container {
		padding: 20rpx;
	}

	.form-section {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 20rpx;
		margin-bottom: 20rpx;
	}

	.section-title {
		font-size: 32rpx;
		color: #00c853;
		margin-bottom: 20rpx;
	}

	.form-item {
		display: flex;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.form-label {
		width: 160rpx;
		color: #00c853;
		font-size: 28rpx;
	}

	.form-input {
		flex: 1;
		font-size: 28rpx;
	}

	.form-value {
		flex: 1;
		color: #666;
		font-size: 28rpx;
	}

	.selected-count {
		background-color: #00c853;
		color: white;
		padding: 5rpx 15rpx;
		border-radius: 20rpx;
		font-size: 24rpx;
	}

	.address-item {
		border-bottom: none;
	}

	.address-container {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.address-input {
		flex: 1;
		font-size: 28rpx;
	}

	.location-btn {
		display: flex;
		align-items: center;
		color: #00c853;
		font-size: 24rpx;
		margin-left: 10rpx;
	}

	.location-icon {
		width: 30rpx;
		height: 30rpx;
		margin-left: 10rpx;
	}

	.salary-container {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.salary-input {
		width: 150rpx;
		padding: 10rpx;
		border: 1rpx solid #ccc;
		border-radius: 10rpx;
		text-align: center;
		font-size: 28rpx;
	}

	.salary-unit {
		margin-left: 15rpx;
		color: #00c853;
		font-size: 28rpx;
	}

	.form-textarea {
		width: 100%;
		height: 150rpx;
		border: 1rpx solid #00c853;
		border-radius: 8rpx;
		padding: 15rpx;
		box-sizing: border-box;
		font-size: 28rpx;
	}

	/* 发布按钮 */
	.publish-btn-container {
		width: 100%;
		position: fixed;
		bottom: 0;
		left: 0;
		background-color: #ffffff;
		padding: 20rpx 0;
		display: flex;
		justify-content: center;
		align-items: center;
		box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
	}

	.publish-btn {
		width: 90%;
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

	.publish-btn:disabled {
		background-color: #cccccc;
		color: #666666;
	}
</style>