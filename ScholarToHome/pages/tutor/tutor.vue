<template>
	<view>
		<!-- 顶部栏 -->
		<view class="main-container">
			<!-- 当前位置按钮 -->
			<view class="current-location-container">
				<view class="current-location-text" @click="openLocationSelection">
					<image class="location-icon" src="/static/fonts/location-icon.png"></image>
					<text class="location-detail">{{ currentname || '点击选择位置' }}</text>
				</view>
			</view>

			<!-- 搜索功能 -->
			<view class="search-container">
				<view class="search-box" @click="searchBoxHandler">
					<uni-icons type="search" size="30" color="#888"></uni-icons>
					<text class="placeholder">输入昵称..</text>
				</view>
			</view>
		</view>

		<!-- 工具栏 -->
		<view class="toolbar">
			<view class="sort-btn" @click="toggleSortDropdown">
				<text>{{ sortOptions[currentSort] }}</text>
				<uni-icons type="arrowdown" size="16" color="#888"></uni-icons>
				<view v-if="showSortDropdown" class="sort-dropdown">
					<view v-for="(option, key) in sortOptions" :key="key" class="sort-option"
						:class="{ active: currentSort === key }" @click.stop="selectSort(key)">
						{{ option }}
					</view>
				</view>
			</view>
			<view class="filter-btn" @click="showFilterModal = true">
				<text>筛选</text>
			</view>
		</view>

		<!-- 家教列表 -->
		<view class="tutor-list">
			<view v-for="tutor in tutorList" :key="tutor.id" class="tutor-card" @click="goToTutorDetail(tutor.id)">
				<view class="tutor-header">
					<view class="tutor-basic-info">
						<view class="avatar-container">
							<image class="tutor-avatar" :src="tutor.avatarUrl || '/static/tab_icons/mine-active.png'"
								mode="aspectFill"></image>
							<view class="gender-badge" :class="getGenderClass(tutor.gender)">
								{{ getGenderIcon(tutor.gender) }}
							</view>
						</view>
						<view class="tutor-info-main">
							<view class="tutor-name-section">
								<text class="tutor-name">{{ tutor.nickname || '未知用户' }}</text>
							</view>
							<view class="tutor-tags">
								<text class="tutor-tag identity-tag">{{ getIdentityText(tutor.identity) }}</text>
								<text v-if="tutor.verifyStatus !== undefined" class="tutor-tag verify-tag"
									:class="getVerifyClass(tutor.verifyStatus)">
									{{ getVerifyText(tutor.verifyStatus) }}
								</text>
							</view>
						</view>
					</view>
					<text class="tutor-price">￥{{ tutor.hourlyRate }}/小时</text>
				</view>

				<view class="tutor-content">
					<view class="content-item">
						<text class="item-label">科目:</text>
						<text
							class="item-text">{{ tutor.subjectNames && tutor.subjectNames.length > 0 ? tutor.subjectNames.join('、') : '未设置科目' }}</text>
					</view>
					<view class="content-item">
						<text class="item-label">方式:</text>
						<text class="item-text">{{ getTeachingMethodsText(tutor.teachingMethod) }}</text>
					</view>
					<view class="content-item">
						<text class="item-label">时间:</text>
						<text class="item-text">{{ tutor.availableTime || '时间灵活' }}</text>
					</view>
					<view class="content-item">
						<text class="item-label">地址:</text>
						<text class="item-text">{{ tutor.address || '地址未知' }}</text>
					</view>
					<view class="content-item description-item" v-if="tutor.description">
						<text class="item-label">简介:</text>
						<text class="item-text">{{ tutor.description }}</text>
					</view>
				</view>

				<view class="tutor-footer">
					<view class="footer-left">
						<text v-if="tutor.distance" class="distance-tag">{{ tutor.distance }}</text>
					</view>
					<view class="footer-right">
						<button class="contact-btn" @click.stop="contactTutor(tutor)">联系TA</button>
					</view>
				</view>
			</view>

			<!-- 加载状态 -->
			<view v-if="isLoading" class="loading-container">
				<uni-load-more status="loading" content="正在加载..."></uni-load-more>
			</view>

			<!-- 加载更多 -->
			<view v-if="hasMore && !isLoading" class="load-more" @click="loadMore">
				<text>加载更多</text>
			</view>

			<!-- 没有更多数据 -->
			<view v-else-if="!hasMore && tutorList.length > 0" class="no-more">
				<text>没有更多数据了</text>
			</view>

			<!-- 空状态 -->
			<view v-if="!isLoading && tutorList.length === 0" class="empty-state">
				<image class="empty-image" src="/static/logo.png" mode="aspectFit"></image>
				<text class="empty-text">暂无符合条件的家教</text>
				<text class="empty-desc">尝试调整筛选条件或刷新页面</text>
				<button class="refresh-btn" @click="refreshData">重新加载</button>
			</view>
		</view>

		<!-- 筛选弹窗 -->
		<view v-if="showFilterModal" class="filter-modal">
			<view class="filter-header">
				<text class="filter-title">筛选</text>
				<view class="filter-actions">
					<view class="reset-btn" @click="resetFilters">重置</view>
					<view class="confirm-btn" @click="applyFilters">确定</view>
				</view>
			</view>

			<view class="filter-section">
				<text class="section-title">科目</text>
				<view class="option-group">
					<view class="option-item" :class="{ active: selectedSubject }" @click="selectSubject">
						{{ selectedSubjectName || '选择科目' }}
					</view>
				</view>
			</view>

			<view class="filter-section">
				<text class="section-title">教师性别</text>
				<view class="option-group">
					<view v-for="gender in genderOptions" :key="gender.value" class="option-item"
						:class="{ active: filters.gender === gender.value }" @click="filters.gender = gender.value">
						{{ gender.label }}
					</view>
				</view>
			</view>

			<view class="filter-section">
				<text class="section-title">教师身份</text>
				<view class="option-group">
					<view v-for="identity in identityOptions" :key="identity.value" class="option-item"
						:class="{ active: filters.identity === identity.value }"
						@click="filters.identity = identity.value">{{ identity.label }}</view>
				</view>
			</view>

			<view class="filter-section">
				<text class="section-title">教学方式</text>
				<view class="method-group">
					<view v-for="method in teachingMethodOptions" :key="method.value" class="method-item"
						:class="{ active: filters.teachingMethods.includes(method.value) }"
						@click="toggleMethod(method.value)">{{ method.label }}</view>
				</view>
			</view>

			<view class="filter-section">
				<text class="section-title">认证状态</text>
				<view class="option-group">
					<view class="option-item" :class="{ active: filters.certified }"
						@click="filters.certified = !filters.certified">
						{{ filters.certified ? '仅显示已认证' : '显示所有' }}
					</view>
				</view>
			</view>
		</view>

		<!-- 遮罩层 -->
		<view v-if="showFilterModal" class="overlay" @click="showFilterModal = false"></view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				currentname: "",
				showSortDropdown: false,
				showFilterModal: false,
				currentSort: 'smart',
				sortOptions: {
					smart: '智能排序',
					distance: '距离最近',
					'price-low': '价格最低',
					'price-high': '价格最高'
				},
				filters: {
					subjectId: null,
					gender: null,
					identity: null,
					teachingMethods: ['OFFLINE'], // 默认上门
					certified: false
				},
				// 科目信息
				selectedSubject: null,
				// 当前位置的经纬度
				currentLocation: null,
				// 分页相关
				pageNum: 1,
				pageSize: 10,
				hasMore: true,
				isLoading: false,
				tutorList: [],
				// 选项数据
				genderOptions: [{
						label: '不限',
						value: null
					},
					{
						label: '男',
						value: 1
					},
					{
						label: '女',
						value: 2
					}
				],
				identityOptions: [{
						label: '不限',
						value: null
					},
					{
						label: '在校大学生',
						value: 'UNDERGRADUATE'
					},
					{
						label: '毕业生',
						value: 'GRADUATE'
					},
					{
						label: '社会人员',
						value: 'SOCIAL'
					}
				],
				teachingMethodOptions: [{
						label: '上门',
						value: 'OFFLINE'
					},
					{
						label: '线上',
						value: 'ONLINE'
					}
				]
			};
		},
		computed: {
			// 获取科目名称
			selectedSubjectName() {
				return this.selectedSubject ? this.selectedSubject.name : '选择科目';
			}
		},
		methods: {
			// 跳转搜索页面
			searchBoxHandler() {
				uni.navigateTo({
					url: '/subpackage/search/search'
				});
			},

			// 打开位置选择界面
			openLocationSelection() {
				const that = this;
				uni.chooseLocation({
					success: function(res) {
						that.currentname = res.name;
						that.currentLocation = {
							latitude: res.latitude,
							longitude: res.longitude
						};
						// 重新加载数据
						that.refreshData();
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

			// 选择科目
			selectSubject() {
				uni.navigateTo({
					url: '/subpackage/select_subject/select_subject?source=parent_demand&selection_mode=single'
				});
			},

			// 排序相关方法
			toggleSortDropdown() {
				this.showSortDropdown = !this.showSortDropdown;
			},

			selectSort(sortKey) {
				this.currentSort = sortKey;
				this.showSortDropdown = false;
				this.refreshData();
			},

			// 筛选相关方法
			toggleMethod(method) {
				const index = this.filters.teachingMethods.indexOf(method);
				if (index > -1) {
					this.filters.teachingMethods.splice(index, 1);
				} else {
					this.filters.teachingMethods.push(method);
				}
			},

			resetFilters() {
				this.filters = {
					subjectId: null,
					gender: null,
					identity: null,
					teachingMethods: ['OFFLINE'],
					certified: false
				};
				this.selectedSubject = null;
			},

			applyFilters() {
				this.showFilterModal = false;
				this.refreshData();
			},

			// 从本地存储获取科目信息
			getSelectedSubjectFromStorage() {
				const subjectData = uni.getStorageSync('demandSelectedSubject');
				console.log('从本地存储获取科目信息:', subjectData);
				if (subjectData) {
					// 解析JSON字符串（如果存储的是字符串）
					let subjectObj;
					if (typeof subjectData === 'string') {
						try {
							subjectObj = JSON.parse(subjectData);
						} catch (e) {
							console.error('解析科目数据失败:', e);
							return;
						}
					} else {
						subjectObj = subjectData;
					}

					// 确保科目数据格式正确
					if (subjectObj && subjectObj.id && subjectObj.name) {
						this.selectedSubject = subjectObj;
						this.filters.subjectId = subjectObj.id;
						console.log('设置科目筛选条件:', this.filters.subjectId, this.selectedSubject.name);
						// 清除本地存储
						uni.removeStorageSync('demandSelectedSubject');
						// 重新加载数据
						this.refreshData();
					}
				}
			},

			// 构建查询参数
			buildQueryParams(pageNum = 1) {
				const params = {
					pageNum: pageNum,
					pageSize: this.pageSize,
					sortType: this.currentSort
				};

				// 添加筛选条件
				if (this.filters.subjectId) {
					params.subjectId = this.filters.subjectId;
				}
				if (this.filters.gender) {
					params.gender = this.filters.gender;
				}
				if (this.filters.identity) {
					params.identity = this.filters.identity;
				}
				if (this.filters.teachingMethods && this.filters.teachingMethods.length > 0) {
					params.teachingMethods = this.filters.teachingMethods;
				}
				if (this.filters.certified) {
					params.certified = this.filters.certified;
				}
				if (this.currentLocation) {
					params.currentLongitude = this.currentLocation.longitude;
					params.currentLatitude = this.currentLocation.latitude;
				}

				return params;
			},

			// 从后端获取家教数据
			async fetchTutors(pageNum = 1) {
				if (this.isLoading) return;

				this.isLoading = true;

				try {
					// 获取token
					const token = uni.getStorageSync('token');
					if (!token) {
						this.isLoading = false;
					}

					// 设置参数
					this.pageNum = pageNum;
					const params = this.buildQueryParams(pageNum);

					console.log('请求参数:', params);

					// 使用uni.request调用接口
					const res = await new Promise((resolve, reject) => {
						uni.request({
							url: 'http://localhost:8080/tutor/enable/getAllByPage',
							method: 'POST',
							header: {
								'Authorization': token,
								'Content-Type': 'application/json'
							},
							data: params,
							success: resolve,
							fail: reject
						});
					});

					console.log('获取家教信息响应:', res);

					if (res.statusCode === 200) {
						if (res.data.code === 200) {
							const newTutors = res.data.data || [];
							console.log('获取到的家教数据:', newTutors);

							if (pageNum === 1) {
								// 第一页，重置数据
								this.tutorList = newTutors;
							} else {
								// 后续页面，追加数据
								this.tutorList = [...this.tutorList, ...newTutors];
							}

							// 更新分页状态
							this.hasMore = newTutors.length === this.pageSize;

						} else if (res.data.code === 300) {
							// 无数据情况
							if (pageNum === 1) {
								this.tutorList = [];
							}
							this.hasMore = false;
							uni.showToast({
								title: res.data.message || '暂无数据',
								icon: 'none'
							});
						} else {
							uni.showToast({
								title: res.data.message || '获取数据失败',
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
					console.error('获取家教信息请求失败:', err);
					uni.showToast({
						title: '网络错误，请稍后重试',
						icon: 'none'
					});
				} finally {
					this.isLoading = false;
				}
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

			// 获取教学方式文本
			getTeachingMethodsText(teachingMethods) {
				if (!teachingMethods) return '未设置';

				const methodMap = {
					'OFFLINE': '上门',
					'ONLINE': '线上'
				};

				if (Array.isArray(teachingMethods)) {
					return teachingMethods.map(method => methodMap[method] || method).join('、');
				} else if (typeof teachingMethods === 'string') {
					return methodMap[teachingMethods] || teachingMethods;
				} else if (typeof teachingMethods === 'object' && teachingMethods.size) {
					// 处理Set类型
					const methods = Array.from(teachingMethods);
					return methods.map(method => methodMap[method] || method).join('、');
				}

				return '未设置';
			},

			// 加载更多数据
			loadMore() {
				if (this.hasMore && !this.isLoading) {
					this.fetchTutors(this.pageNum + 1);
				}
			},

			// 刷新数据
			refreshData() {
				this.fetchTutors(1);
			},

			// 联系家教
			contactTutor(tutor) {
				uni.showModal({
					title: '联系家教',
					content: `确定要联系 ${tutor.nickname} 吗？`,
					success: (res) => {
						if (res.confirm) {
							// 跳转到聊天页面
							uni.navigateTo({
								url: `/subpackage/chat/chat?userId=${tutor.userId}`
							});
						}
					}
				});
			},

			// 跳转到家教详情
			goToTutorDetail(tutorId) {
				const userInfo = uni.getStorageSync('userInfo');
				// 检查用户是否登录
				if (!userInfo) {
					uni.showModal({
						title: '提示',
						content: '请先登录',
						success: (res) => {
							if (res.confirm) {
								uni.navigateTo({
									url: '/subpackage/login/login'
								})
							}
						}
					})
					return
				}

				uni.navigateTo({
					url: `/subpackage/tutor_detail/tutor_detail?id=${tutorId}`
				});
			}
		},
		onLoad() {
			// 页面加载时获取数据
			this.refreshData();
		},
		onShow() {
			// 页面显示时检查是否有科目选择数据
			this.getSelectedSubjectFromStorage();
		},
		onReachBottom() {
			// 上拉加载更多
			this.loadMore();
		},
		onPullDownRefresh() {
			// 下拉刷新
			this.refreshData();
			setTimeout(() => {
				uni.stopPullDownRefresh();
			}, 1000);
		}
	};
</script>

<style lang="scss">
	/* 主容器 */
	.main-container {
		display: flex;
		width: 100%;
		padding: 15rpx;
		background-color: #ffffff;
		box-sizing: border-box;
		gap: 20rpx;
	}

	/* 当前位置文字 */
	.current-location-container {
		flex: 1;
		min-width: 0;
	}

	.current-location-text {
		display: flex;
		align-items: center;
		padding: 12rpx 15rpx;
		font-size: 28rpx;
		color: #333333;
		cursor: pointer;
		background-color: #f9f9f9;
		border-radius: 8rpx;
		height: 60rpx;
		box-sizing: border-box;
	}

	.location-icon {
		width: 32rpx;
		height: 32rpx;
		margin-right: 8rpx;
		flex-shrink: 0;
	}

	.location-detail {
		flex: 1;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #333333;
		min-width: 0;
	}

	/* 搜索框 */
	.search-container {
		flex: 1;
		min-width: 0;
	}

	.search-box {
		height: 60rpx;
		width: 100%;
		background-color: #f0f0f0;
		border-radius: 30rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		cursor: pointer;
		box-sizing: border-box;
	}

	.placeholder {
		font-size: 24rpx;
		color: #888888;
		margin-left: 10rpx;
	}

	/* 工具栏 - 修改为左右布局 */
	.toolbar {
		display: flex;
		justify-content: space-between;
		padding: 20rpx 15rpx;
		background-color: #fff;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.sort-btn,
	.filter-btn {
		display: flex;
		align-items: center;
		padding: 12rpx 24rpx;
		background-color: #f9f9f9;
		border-radius: 8rpx;
		font-size: 28rpx;
		position: relative;
	}

	.sort-dropdown {
		position: absolute;
		top: 100%;
		left: 0;
		width: 200rpx;
		background-color: #fff;
		border-radius: 8rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
		z-index: 100;
	}

	.sort-option {
		padding: 20rpx 24rpx;
		font-size: 28rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.sort-option.active {
		color: #ff6b6b;
	}

	.sort-option:last-child {
		border-bottom: none;
	}

	/* 家教列表 */
	.tutor-list {
		padding: 20rpx 15rpx;
		min-height: 60vh;
	}

	.tutor-card {
		background-color: #fff;
		border-radius: 12rpx;
		padding: 30rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	}

	.tutor-header {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		margin-bottom: 20rpx;
	}

	.tutor-basic-info {
		display: flex;
		align-items: flex-start;
		flex: 1;
	}

	.avatar-container {
		position: relative;
		margin-right: 20rpx;
	}

	.tutor-avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
	}

	.gender-badge {
		position: absolute;
		bottom: -4rpx;
		right: -4rpx;
		width: 32rpx;
		height: 32rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 20rpx;
		font-weight: bold;
		color: #fff;
		border: 2rpx solid #fff;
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

	.tutor-info-main {
		flex: 1;
	}

	.tutor-name-section {
		display: flex;
		align-items: center;
		margin-bottom: 8rpx;
	}

	.tutor-name {
		font-size: 32rpx;
		font-weight: 600;
		color: #333;
	}

	.tutor-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 10rpx;
	}

	.tutor-tag {
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 20rpx;
	}

	.identity-tag {
		background-color: #e6f7ff;
		color: #1890ff;
		border: 1rpx solid #91d5ff;
	}

	.verify-tag {
		font-size: 20rpx;
		padding: 4rpx 12rpx;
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

	.tutor-price {
		font-size: 32rpx;
		color: #ff6b6b;
		font-weight: 600;
	}

	/* 中间内容区域 */
	.tutor-content {
		margin-bottom: 20rpx;
	}

	.content-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 12rpx;
		font-size: 26rpx;
		color: #666;
		line-height: 1.4;
	}

	.item-label {
		color: #888;
		margin-right: 10rpx;
		flex-shrink: 0;
	}

	.item-text {
		flex: 1;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.description-item .item-text {
		white-space: normal;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	/* 底部区域 */
	.tutor-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-top: 20rpx;
		border-top: 1rpx solid #f0f0f0;
	}

	.footer-left {
		display: flex;
		align-items: center;
	}

	.distance-tag {
		font-size: 20rpx;
		padding: 6rpx 12rpx;
		background-color: #fff7e6;
		color: #fa8c16;
		border: 1rpx solid #ffd591;
		border-radius: 20rpx;
	}

	.contact-btn {
		background-color: #ff6b6b;
		color: #fff;
		border: none;
		border-radius: 20rpx;
		padding: 8rpx 20rpx;
		font-size: 24rpx;
		flex-shrink: 0;
	}

	/* 筛选弹窗 */
	.filter-modal {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #fff;
		border-radius: 24rpx 24rpx 0 0;
		padding: 40rpx;
		z-index: 1000;
		box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.1);
		max-height: 80vh;
		overflow-y: auto;
	}

	.filter-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 40rpx;
		padding-bottom: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.filter-title {
		font-size: 36rpx;
		font-weight: 600;
		color: #333;
	}

	.filter-actions {
		display: flex;
	}

	.reset-btn,
	.confirm-btn {
		padding: 16rpx 30rpx;
		border-radius: 8rpx;
		font-size: 28rpx;
		margin-left: 20rpx;
	}

	.reset-btn {
		background-color: #f9f9f9;
		color: #333;
	}

	.confirm-btn {
		background-color: #ff6b6b;
		color: #fff;
	}

	.filter-section {
		margin-bottom: 50rpx;
	}

	.section-title {
		font-size: 32rpx;
		font-weight: 600;
		color: #333;
		margin-bottom: 30rpx;
		display: block;
	}

	.option-group {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.option-item {
		padding: 16rpx 30rpx;
		background-color: #f9f9f9;
		border-radius: 8rpx;
		font-size: 28rpx;
		color: #333;
		cursor: pointer;
	}

	.option-item.active {
		background-color: #ff6b6b;
		color: #fff;
	}

	.method-group {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 20rpx;
	}

	.method-item {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 20rpx 30rpx;
		background-color: #f9f9f9;
		border-radius: 8rpx;
		font-size: 28rpx;
		color: #333;
		cursor: pointer;
	}

	.method-item.active {
		background-color: #ff6b6b;
		color: #fff;
	}

	/* 遮罩层 */
	.overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		z-index: 999;
	}

	/* 加载更多 */
	.load-more,
	.no-more {
		text-align: center;
		padding: 30rpx;
		font-size: 28rpx;
		color: #888;
	}

	.load-more {
		color: #ff6b6b;
	}

	/* 加载状态 */
	.loading-container {
		padding: 40rpx;
		text-align: center;
	}

	/* 空状态 */
	.empty-state {
		text-align: center;
		padding: 100rpx 40rpx;
	}

	.empty-image {
		width: 200rpx;
		height: 200rpx;
		margin-bottom: 30rpx;
	}

	.empty-text {
		display: block;
		font-size: 32rpx;
		color: #999;
		margin-bottom: 15rpx;
	}

	.empty-desc {
		display: block;
		font-size: 26rpx;
		color: #ccc;
		margin-bottom: 40rpx;
	}

	.refresh-btn {
		background-color: #ff6b6b;
		color: #fff;
		border: none;
		border-radius: 8rpx;
		padding: 20rpx 40rpx;
		font-size: 28rpx;
	}
</style>