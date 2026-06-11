<template>
	<view class="tutor-detail-container">
		<!-- 顶部头像和基本信息 -->
		<view class="header-section">
			<view class="avatar-section">
				<image class="tutor-avatar" :src="tutorInfo.avatarUrl || '/static/tab_icons/mine-active.png'"
					mode="aspectFill"></image>
				<view class="gender-badge" :class="getGenderClass(tutorInfo.gender)">
					{{ getGenderIcon(tutorInfo.gender) }}
				</view>
			</view>
			<view class="basic-info">
				<view class="name-section">
					<text class="tutor-name">{{ tutorInfo.nickname || '未知用户' }}</text>
				</view>
				<view class="identity-section">
					<view class="identity-tag">
						{{ getIdentityText(tutorInfo.identity) }}
					</view>
					<view class="verify-badge" :class="getVerifyClass(tutorInfo.verifyStatus)">
						{{ getVerifyText(tutorInfo.verifyStatus) }}
					</view>
				</view>
			</view>
		</view>

		<!-- 地址信息 -->
		<view class="info-section address-section" @click="openLocationMap">
			<view class="section-title">
				<text class="title-text">地址</text>
			</view>
			<view class="address-content">
				<text class="address-text">{{ tutorInfo.address || '地址未知' }}</text>
				<view class="location-icon-wrapper">
					<uni-icons type="location-filled" size="20" color="#ff6b6b"></uni-icons>
				</view>
			</view>
		</view>

		<!-- 授课类型 -->
		<view class="info-section">
			<view class="section-title">
				<text class="title-text">授课类型</text>
			</view>
			<view class="teaching-methods">
				<view v-for="method in getTeachingMethodArray(tutorInfo.teachingMethod)" :key="method"
					class="method-tag">
					{{ method }}
				</view>
			</view>
		</view>

		<!-- 教授科目 -->
		<view class="info-section">
			<view class="section-title">
				<text class="title-text">教授科目</text>
			</view>
			<view class="subjects-grid">
				<view v-for="subject in tutorInfo.subjectNames" :key="subject" class="subject-tag">
					{{ subject }}
				</view>
			</view>
		</view>

		<!-- 薪资要求 -->
		<view class="info-section">
			<view class="section-title">
				<text class="title-text">薪资要求</text>
			</view>
			<view class="salary-content">
				<text class="hourly-rate">{{ tutorInfo.hourlyRate }}元/小时</text>
				<text v-if="tutorInfo.salaryRemark" class="salary-remark">{{ tutorInfo.salaryRemark }}</text>
			</view>
		</view>

		<!-- 可预约时段 -->
		<view class="info-section">
			<view class="section-title">
				<text class="title-text">可预约时段</text>
			</view>
			<view class="time-content">
				<text class="time-text">{{ tutorInfo.availableTime || '时间灵活' }}</text>
			</view>
		</view>

		<!-- 简介 -->
		<view class="info-section" v-if="tutorInfo.description">
			<view class="section-title">
				<text class="title-text">简介</text>
			</view>
			<view class="description-content">
				<text class="description-text">{{ tutorInfo.description }}</text>
			</view>
		</view>

		<!-- 底部固定区域 -->
		<view class="bottom-fixed-section">
			<!-- 提示信息 -->
			<view class="tip-section">
				<text class="tip-text">您可直接发消息联系教员，询问沟通家教事宜</text>
			</view>

			<!-- 底部操作栏 -->
			<view class="footer-section">
				<button class="contact-btn" @click="contactTutor">发消息</button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				tutorId: null,
				tutorInfo: {
					id: null,
					userId: null,
					address: '',
					identity: '',
					teachingMethod: [],
					subjectNames: [],
					hourlyRate: 0,
					salaryRemark: '',
					availableTime: '',
					description: '',
					nickname: '',
					avatarUrl: '',
					gender: 0,
					verifyStatus: 0
				}
			};
		},
		onLoad(options) {
			if (options.id) {
				this.tutorId = options.id;
				this.fetchTutorDetail();
			} else {
				uni.showToast({
					title: '参数错误',
					icon: 'none'
				});
				setTimeout(() => {
					uni.navigateBack();
				}, 1500);
			}
		},
		methods: {
			// 获取家教详情
			async fetchTutorDetail() {
				try {
					const token = uni.getStorageSync('token');
					if (!token) {
						uni.showToast({
							title: '请先登录',
							icon: 'none'
						});
						return;
					}

					const res = await new Promise((resolve, reject) => {
						uni.request({
							url: `http://localhost:8080/tutor/detail/${this.tutorId}`,
							method: 'GET',
							header: {
								'Authorization': token
							},
							success: resolve,
							fail: reject
						});
					});

					if (res.statusCode === 200) {
						if (res.data.code === 200) {
							this.tutorInfo = {
								...this.tutorInfo,
								...res.data.data
							};
							console.log('获取家教详情成功:', this.tutorInfo);
						} else {
							uni.showToast({
								title: res.data.message || '获取详情失败',
								icon: 'none'
							});
						}
					} else {
						uni.showToast({
							title: `请求失败，状态码: ${res.statusCode}`,
							icon: 'none'
						});
					}
				} catch (err) {
					console.error('获取家教详情失败:', err);
					uni.showToast({
						title: '网络错误，请稍后重试',
						icon: 'none'
					});
				}
			},

			// 获取性别图标
			getGenderIcon(gender) {
				const genderMap = {
					1: '♂',
					2: '♀'
				};
				return genderMap[gender] || '?';
			},

			// 获取性别样式类
			getGenderClass(gender) {
				const genderClassMap = {
					1: 'gender-male',
					2: 'gender-female'
				};
				return genderClassMap[gender] || 'gender-unknown';
			},

			// 获取身份文本
			getIdentityText(identity) {
				const identityMap = {
					'UNDERGRADUATE': '在校大学生',
					'GRADUATE': '毕业生',
					'SOCIAL': '社会人员'
				};
				return identityMap[identity] || '未知身份';
			},

			// 获取认证文本
			getVerifyText(verifyStatus) {
				const verifyMap = {
					0: '身份证认证',
					1: '学生证认证',
					2: '教师证认证'
				};
				return verifyMap[verifyStatus] || '未认证';
			},

			// 获取认证样式类
			getVerifyClass(verifyStatus) {
				const verifyClassMap = {
					0: 'verify-id',
					1: 'verify-student',
					2: 'verify-teacher'
				};
				return verifyClassMap[verifyStatus] || 'verify-unknown';
			},

			// 获取教学方式数组
			getTeachingMethodArray(teachingMethod) {
				if (!teachingMethod) return [];

				const methodMap = {
					'OFFLINE': '上门',
					'ONLINE': '线上'
				};

				if (Array.isArray(teachingMethod)) {
					return teachingMethod.map(method => methodMap[method] || method);
				} else if (typeof teachingMethod === 'string') {
					return [methodMap[teachingMethod] || teachingMethod];
				} else if (typeof teachingMethod === 'object' && teachingMethod.size) {
					const methods = Array.from(teachingMethod);
					return methods.map(method => methodMap[method] || method);
				}

				return [];
			},

			// 打开地图定位 - 修正版本，直接定位到地址
			async openLocationMap() {
				if (!this.tutorInfo.address || this.tutorInfo.address === '地址未知') {
					uni.showToast({
						title: '地址信息不完整',
						icon: 'none'
					});
					return;
				}

				try {
					uni.showLoading({
						title: '定位中...'
					});

					// 使用地址解析获取经纬度
					const coordinates = await this.geocodeAddress(this.tutorInfo.address);

					if (coordinates) {
						// 使用uni.openLocation直接打开地图并定位
						uni.openLocation({
							latitude: coordinates.latitude,
							longitude: coordinates.longitude,
							name: this.tutorInfo.nickname + '的地址',
							address: this.tutorInfo.address,
							scale: 18,
							success: () => {
								console.log('打开地图定位成功');
							},
							fail: (err) => {
								console.error('打开地图失败:', err);
								this.showManualMapOption();
							}
						});
					} else {
						this.showManualMapOption();
					}
				} catch (error) {
					console.error('定位失败:', error);
					this.showManualMapOption();
				} finally {
					uni.hideLoading();
				}
			},

			// 使用腾讯地图API进行地址解析
			async geocodeAddress(address) {
				return new Promise((resolve) => {
					// 腾讯地图地理编码API
					const key = 'ODSBZ-2QKY7-GDTXO-HPDEI-WVTRS-OTFTP'; // 需要替换为实际的腾讯地图key
					const url =
						`https://apis.map.qq.com/ws/geocoder/v1/?address=${encodeURIComponent(address)}&key=${key}`;

					uni.request({
						url: url,
						success: (res) => {
							if (res.statusCode === 200 && res.data.status === 0) {
								const location = res.data.result.location;
								resolve({
									latitude: location.lat,
									longitude: location.lng
								});
							} else {
								console.error('地址解析失败:', res.data);
								resolve(null);
							}
						},
						fail: (err) => {
							console.error('地址解析请求失败:', err);
							resolve(null);
						}
					});
				});
			},

			// 显示手动操作选项
			showManualMapOption() {
				uni.showModal({
					title: '提示',
					content: '无法直接定位到该地址，您可以选择其他方式查看位置',
					confirmText: '在地图中搜索',
					cancelText: '复制地址',
					success: (res) => {
						if (res.confirm) {
							// 在地图中搜索该地址
							uni.openLocation({
								name: this.tutorInfo.address,
								success: () => {
									console.log('打开地图搜索成功');
								},
								fail: () => {
									uni.showToast({
										title: '打开地图失败',
										icon: 'none'
									});
								}
							});
						} else if (res.cancel) {
							// 复制地址
							uni.setClipboardData({
								data: this.tutorInfo.address,
								success: () => {
									uni.showToast({
										title: '地址已复制',
										icon: 'success'
									});
								}
							});
						}
					}
				});
			},

			// 联系家教
			contactTutor() {
				uni.showModal({
					title: '联系家教',
					content: `确定要联系 ${this.tutorInfo.nickname} 吗？`,
					success: (res) => {
						if (res.confirm) {
							// 跳转到聊天页面
							uni.navigateTo({
								url: `/subpackage/chat/chat?userId=${tutor.userId}`
							});
						}
					}
				});
			}
		}
	}
</script>

<style lang="scss">
	.tutor-detail-container {
		padding: 30rpx;
		padding-bottom: 200rpx;
		/* 增加底部内边距以适应固定底部内容 */
		background-color: #f8f8f8;
		min-height: 100vh;
		box-sizing: border-box;
	}

	/* 顶部头像和基本信息 */
	.header-section {
		display: flex;
		align-items: flex-start;
		background-color: #fff;
		padding: 40rpx;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
	}

	.avatar-section {
		position: relative;
		margin-right: 30rpx;
	}

	.tutor-avatar {
		width: 120rpx;
		height: 120rpx;
		border-radius: 50%;
	}

	.gender-badge {
		position: absolute;
		bottom: 0;
		right: 0;
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24rpx;
		font-weight: bold;
		color: #fff;
		border: 4rpx solid #fff;
	}

	.gender-male {
		background-color: #1890ff;
	}

	.gender-female {
		background-color: #ff4d94;
	}

	.gender-unknown {
		background-color: #999;
	}

	.basic-info {
		flex: 1;
	}

	.name-section {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.tutor-name {
		font-size: 36rpx;
		font-weight: 600;
		color: #333;
		margin-right: 20rpx;
	}

	/* 新增：身份和认证信息在同一行 */
	.identity-section {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.identity-tag {
		display: inline-block;
		font-size: 24rpx;
		padding: 6rpx 16rpx;
		background-color: #e6f7ff;
		color: #1890ff;
		border: 1rpx solid #91d5ff;
		border-radius: 20rpx;
	}

	.verify-badge {
		font-size: 22rpx;
		padding: 6rpx 16rpx;
		border-radius: 20rpx;
	}

	.verify-id {
		background-color: #fff7e6;
		color: #fa8c16;
		border: 1rpx solid #ffd591;
	}

	.verify-student {
		background-color: #f6ffed;
		color: #52c41a;
		border: 1rpx solid #b7eb8f;
	}

	.verify-teacher {
		background-color: #e6f7ff;
		color: #1890ff;
		border: 1rpx solid #91d5ff;
	}

	.verify-unknown {
		background-color: #f9f9f9;
		color: #999;
		border: 1rpx solid #ddd;
	}

	/* 信息区块通用样式 */
	.info-section {
		background-color: #fff;
		padding: 30rpx;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
	}

	.section-title {
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.title-text {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	/* 地址信息 */
	.address-section {
		cursor: pointer;
		transition: all 0.3s ease;
	}

	.address-section:active {
		background-color: #f9f9f9;
		transform: scale(0.99);
	}

	.address-content {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.address-text {
		font-size: 28rpx;
		color: #666;
		flex: 1;
		margin-right: 20rpx;
	}

	.location-icon-wrapper {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 60rpx;
		height: 60rpx;
		background-color: #fff7e6;
		border-radius: 50%;
		flex-shrink: 0;
	}

	/* 授课类型 */
	.teaching-methods {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.method-tag {
		font-size: 26rpx;
		padding: 10rpx 20rpx;
		background-color: #f6ffed;
		color: #52c41a;
		border: 1rpx solid #b7eb8f;
		border-radius: 20rpx;
	}

	/* 教授科目 - 修改为蓝色背景 */
	.subjects-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.subject-tag {
		font-size: 26rpx;
		padding: 10rpx 20rpx;
		background-color: #1890ff;
		color: #fff;
		border-radius: 20rpx;
	}

	/* 薪资要求 */
	.salary-content {
		display: flex;
		flex-direction: column;
	}

	.hourly-rate {
		font-size: 32rpx;
		color: #ff6b6b;
		font-weight: 600;
		margin-bottom: 10rpx;
	}

	.salary-remark {
		font-size: 26rpx;
		color: #999;
	}

	/* 可预约时段 */
	.time-content {
		font-size: 28rpx;
		color: #666;
	}

	/* 简介 */
	.description-content {
		font-size: 28rpx;
		color: #666;
		line-height: 1.6;
	}

	/* 底部固定区域 */
	.bottom-fixed-section {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		z-index: 1000;
		background: #1890ff;
		padding: 20rpx 30rpx 30rpx;
		box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.1);
	}

	/* 提示信息 */
	.tip-section {
		text-align: center;
		margin-bottom: 20rpx;
	}

	.tip-text {
		font-size: 24rpx;
		color: #ffffff;
		line-height: 1.4;
	}

	/* 底部操作栏 */
	.footer-section {
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.contact-btn {
		width: 200rpx;
		height: 70rpx;
		background-color: #ff6b6b;
		color: #fff;
		border: none;
		border-radius: 35rpx;
		font-size: 28rpx;
		font-weight: 600;
		line-height: 70rpx;
		transition: all 0.3s ease;
	}

	.contact-btn:active {
		transform: scale(0.98);
		background-color: #ff5252;
	}
</style>