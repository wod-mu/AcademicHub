<template>
	<view class="container">
		<!-- 基本信息 -->
		<view class="section-title">基本信息</view>

		<view class="form-item">
			<text class="form-label">出生年月</text>
			<picker mode="date" :value="birthday" :start="earliestDate" :end="today" @change="bindDateChange">
				<text class="form-value">{{ birthday || '选择出生年月' }}</text>
			</picker>
		</view>

		<view class="form-item" @click="openLocationSelector">
			<text class="form-label">常驻地址</text>
			<text class="form-value">{{ address || '点击右侧图标，设置地图位置（重要）' }}</text>
			<image class="location-icon" src="/static/fonts/location-icon.png"></image>
		</view>

		<view class="form-item">
			<text class="form-label">身份</text>
			<view class="identity-options">
				<text class="identity-option" :class="{ selected: identity === 'UNDERGRADUATE' }"
					@click="selectIdentity('UNDERGRADUATE')">
					在校生
				</text>
				<text class="identity-option" :class="{ selected: identity === 'GRADUATE' }"
					@click="selectIdentity('GRADUATE')">
					毕业生
				</text>
				<text class="identity-option" :class="{ selected: identity === 'SOCIAL' }"
					@click="selectIdentity('SOCIAL')">
					社会人员
				</text>
			</view>
		</view>

		<!-- 授课信息 -->
		<view class="section-title">授课信息</view>

		<view class="form-item">
			<text class="form-label">授课类型</text>
			<view class="teaching-options">
				<text class="teaching-option" :class="{ selected: teachingTypes.includes('ONLINE') }"
					@click="toggleTeachingType('ONLINE')">
					线上
				</text>
				<text class="teaching-option" :class="{ selected: teachingTypes.includes('OFFLINE') }"
					@click="toggleTeachingType('OFFLINE')">
					线下
				</text>
			</view>
		</view>

		<view class="form-item" @click="navigateToSubjects">
			<text class="form-label">教授科目</text>
			<text class="form-value">{{ subjectDisplay || '选择教授科目' }}</text>
			<view class="selected-count" v-if="selectedSubjects.length > 0">
				{{ selectedSubjects.length }}门
			</view>
		</view>

		<view class="form-item">
			<text class="form-label">薪资要求</text>
			<view class="salary-container">
				<input class="salary-input" type="number" placeholder="0" v-model.number="salary" />
				<text class="salary-unit">元/小时</text>
			</view>
		</view>

		<view class="form-item">
			<text class="form-label">薪资备注</text>
			<textarea class="form-textarea" placeholder="如：小学作业辅导100元/时；其他预约时再议" v-model="salaryRemarks" />
		</view>

		<view class="form-item">
			<text class="form-label">可预约时段</text>
			<textarea class="form-textarea" placeholder="如：周六下午1点-5点；其他时段预约时再议" v-model="availableTime" />
		</view>

		<view class="form-item">
			<text class="form-label">简介</text>
			<textarea class="form-textarea" placeholder="必填，如：姓名，年龄，教育经历，家教经历，教学内容如有家教业绩，获奖经历，请尽量写明外教请注明国籍 建议不少于80字"
				v-model="profile" />
		</view>

		<!-- 保存按钮 -->
		<view class="save-btn-container">
			<button class="save-btn" :disabled="saving" @click="saveInfo">
				{{ saving ? '保存中...' : '保存' }}
			</button>
		</view>
	</view>
</template>

<script>
	import {
		format
	} from 'date-fns';

	export default {
		data() {
			return {
				today: '', // 当前日期
				earliestDate: '1900-01-01', // 最早可选日期
				birthday: '', // 出生年月
				address: '', // 常驻地址
				identity: '', // 身份
				teachingTypes: [], // 授课类型
				selectedSubjects: [], // 选中的科目数组
				salary: 0, // 薪资要求
				salaryRemarks: '', // 薪资备注
				availableTime: '', // 可预约时段
				profile: '', // 简介
				saving: false, // 保存中状态
				isDataLoaded: false, // 标记数据是否已加载
			};
		},
		computed: {
			// 计算科目显示文本
			subjectDisplay() {
				if (!this.selectedSubjects.length) return '';
				return this.selectedSubjects.map(item => item.name).join('，');
			},
			// 获取科目ID列表
			subjectIds() {
				return this.selectedSubjects.map(item => item.id);
			}
		},
		methods: {
			// 初始化日期
			initDate() {
				const now = new Date();
				this.today = format(now, 'yyyy-MM-dd');
			},
			// 日期选择
			bindDateChange(e) {
				this.birthday = e.detail.value;
			},
			// 打开位置选择
			openLocationSelector() {
				const that = this;
				uni.chooseLocation({
					success: function(res) {
						that.address = res.address;
						console.log('地址数据:', res);
						console.log('新选择的地址:', that.address);
					}
				});
			},
			// 选择身份
			selectIdentity(type) {
				this.identity = type;
			},
			// 切换授课类型
			toggleTeachingType(type) {
				if (this.teachingTypes.includes(type)) {
					this.teachingTypes = this.teachingTypes.filter(item => item !== type);
				} else {
					this.teachingTypes.push(type);
				}
			},
			// 跳转到科目选择
			navigateToSubjects() {
				uni.navigateTo({
					url: '/subpackage/select_subject/select_subject'
				});
			},
			// 加载选中的科目
			loadSelectedSubjects() {
				try {
					const storedSubjects = uni.getStorageSync('selectedSubjects');
					if (storedSubjects) {
						// 确保数据是数组格式
						if (Array.isArray(storedSubjects)) {
							this.selectedSubjects = storedSubjects;
						} else {
							console.warn('selectedSubjects 不是数组格式:', storedSubjects);
							this.selectedSubjects = [];
						}
					} else {
						this.selectedSubjects = [];
					}
					console.log('加载的科目数据:', this.selectedSubjects);
				} catch (e) {
					console.error('加载已选科目失败:', e);
					this.selectedSubjects = [];
				}
			},
			// 加载家教信息
			loadTutorInfos() {
				// 如果数据已经加载过，不再重复加载
				if (this.isDataLoaded) {
					return;
				}
				
				try {
					const storedTutorInfo = uni.getStorageSync('tutorInfo');
					if (storedTutorInfo) {
						const tutorInfo = JSON.parse(storedTutorInfo);
						this.birthday = tutorInfo.birthDate || '';
						this.address = tutorInfo.address || '';
						this.identity = tutorInfo.identity || '';
						this.teachingTypes = tutorInfo.teachingMethod || [];
						this.salary = tutorInfo.hourlyRate || 0;
						this.salaryRemarks = tutorInfo.salaryRemark || '';
						this.availableTime = tutorInfo.availableTime || '';
						this.profile = tutorInfo.description || '';

						// 如果有科目信息，但当前没有选中的科目，则使用 tutorInfo 中的科目
						if (tutorInfo.subjectIds && tutorInfo.subjectIds.length > 0 && this.selectedSubjects.length === 0) {
							// 从 selectedSubjects 中查找对应的科目名称
							const storedSubjects = uni.getStorageSync('selectedSubjects');
							if (storedSubjects && storedSubjects.length > 0) {
								// 根据 tutorInfo 中的 subjectIds 从 storedSubjects 中匹配完整的科目信息
								this.selectedSubjects = tutorInfo.subjectIds.map(id => {
									const foundSubject = storedSubjects.find(subject => subject.id === id);
									return foundSubject || {
										id,
										name: `科目${id}`
									};
								});
							} else {
								// 如果没有 storedSubjects，使用默认名称
								this.selectedSubjects = tutorInfo.subjectIds.map(id => ({
									id,
									name: `科目${id}`
								}));
							}
						}
						
						// 标记数据已加载
						this.isDataLoaded = true;
						console.log('家教信息加载完成，地址:', this.address);
					}
				} catch (e) {
					console.error('加载教师信息失败:', e);
				}
			},
			// 保存信息
			async saveInfo() {
				// 验证必填字段
				if (!this.birthday) {
					return uni.$showMessage('请选择出生年月');
				}
				if (!this.address) {
					return uni.$showMessage('请选择常驻地址');
				}
				if (!this.identity) {
					return uni.$showMessage('请选择身份');
				}
				if (this.teachingTypes.length === 0) {
					return uni.$showMessage('请选择授课方式');
				}
				if (this.selectedSubjects.length === 0) {
					return uni.$showMessage('请选择教授科目');
				}
				if (!this.salary || this.salary <= 0) {
					return uni.$showMessage('请输入正确的薪资要求');
				}
				if (!this.availableTime) {
					return uni.$showMessage('请输入可预约时段');
				}
				if (!this.profile) {
					return uni.$showMessage('请填写简介');
				}

				this.saving = true;

				try {
					// 构建请求数据
					const requestData = {
						birthDate: this.birthday,
						address: this.address,
						identity: this.identity,
						teachingMethod: this.teachingTypes,
						subjectIds: this.subjectIds,
						hourlyRate: this.salary,
						salaryRemark: this.salaryRemarks,
						availableTime: this.availableTime,
						description: this.profile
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
						title: '保存中...',
						mask: true
					});

					// 使用 uni.request 调用接口
					await new Promise((resolve, reject) => {
						uni.request({
							url: 'http://localhost:8080/tutor/save',
							method: 'POST',
							header: {
								'Authorization': token,
								'Content-Type': 'application/json'
							},
							data: requestData,
							success: (res) => {
								console.log('保存家教信息响应:', res.data);

								if (res.statusCode === 200) {
									if (res.data.code === 200) {
										// 保存到本地存储
										const tutorInfo = res.data.data;
										uni.setStorageSync('tutorInfo', JSON.stringify(tutorInfo));

										// 确保选中的科目也保存到本地存储
										if (this.selectedSubjects && this.selectedSubjects.length > 0) {
											uni.setStorageSync('selectedSubjects', this.selectedSubjects);
										}

										uni.$showMessage('保存成功');
										setTimeout(() => {
											uni.navigateBack({
												delta: 1
											});
										}, 1500);
										resolve(res.data);
									} else {
										uni.$showMessage(res.data.message || '保存失败');
										reject(new Error(res.data.message || '保存失败'));
									}
								} else {
									uni.$showMessage(`请求失败，状态码: ${res.statusCode}`);
									reject(new Error(`请求失败，状态码: ${res.statusCode}`));
								}
							},
							fail: (err) => {
								console.error('保存家教信息请求失败:', err);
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
					console.error('保存失败:', error);
					this.saving = false;
				}
			}
		},
		onLoad() {
			this.initDate();
			this.loadSelectedSubjects();
			this.loadTutorInfos();
		},
		onShow() {
			console.log('页面显示，重新加载科目数据');

			// 每次页面显示时只重新加载科目数据，不覆盖其他表单数据
			this.loadSelectedSubjects();

			// 调试信息
			console.log('当前选中的科目:', this.selectedSubjects);
			console.log('从本地存储加载的科目:', uni.getStorageSync('selectedSubjects'));
			console.log('当前地址:', this.address);
		}
	};
</script>

<style lang="scss">
	/* 样式保持不变 */
	.container {
		background-color: #f5f5f5;
		min-height: 100vh;
	}

	.section-title {
		font-size: 32rpx;
		color: #00c853;
		margin: 40rpx 0 20rpx 30rpx;
	}

	.form-item {
		display: flex;
		align-items: center;
		background-color: #ffffff;
		padding: 25rpx 30rpx;
		margin: 0 20rpx 20rpx;
		border-radius: 16rpx;
		position: relative;
	}

	.form-label {
		width: 160rpx;
		color: #00c853;
		font-size: 28rpx;
	}

	.form-value {
		flex: 1;
		color: #666;
		font-size: 28rpx;
	}

	.location-icon {
		width: 40rpx;
		height: 40rpx;
		position: absolute;
		right: 30rpx;
	}

	.selected-count {
		position: absolute;
		right: 30rpx;
		background-color: #00c853;
		color: white;
		padding: 5rpx 15rpx;
		border-radius: 20rpx;
		font-size: 24rpx;
	}

	.identity-options {
		display: flex;
		flex: 1;
		justify-content: space-between;
	}

	.identity-option {
		padding: 10rpx 20rpx;
		border: 1rpx solid #ccc;
		border-radius: 10rpx;
		font-size: 24rpx;
	}

	.identity-option.selected {
		border-color: #00c853;
		color: #00c853;
	}

	.teaching-options {
		display: flex;
		flex: 1;
		justify-content: center;
	}

	.teaching-option {
		padding: 10rpx 20rpx;
		border: 1rpx solid #ccc;
		border-radius: 10rpx;
		font-size: 24rpx;
		margin-right: 30rpx;
	}

	.teaching-option.selected {
		border-color: #00c853;
		color: #00c853;
	}

	.form-textarea {
		width: 100%;
		height: 150rpx;
		border: 1rpx solid #00c853;
		border-radius: 10rpx;
		padding: 20rpx;
		box-sizing: border-box;
		font-size: 28rpx;
		color: #666;
		flex: 1;
	}

	.salary-container {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.salary-input {
		width: 100rpx;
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

	.save-btn-container {
		width: 100%;
		padding: 50rpx 0;
		display: flex;
		justify-content: center;
	}

	.save-btn {
		width: 60%;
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

	.save-btn:disabled {
		background-color: #cccccc;
		color: #666666;
	}
</style>