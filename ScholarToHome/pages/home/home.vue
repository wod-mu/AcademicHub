<template>
	<view class="container">
		<!-- 轮播图区域 设置小圆点 自动轮播 轮播间隔3s 轮播过程1s 衔接轮播-->
		<swiper :indicator-dots="true" :autoplay="true" :interval="3000" :duration="1000" :circular="true"
			class="swiper-container">
			<!-- 轮播图的item项 -->
			<swiper-item v-for="(item, i) in swiperList" :key="i">
				<!-- 动态绑定src属性 点击跳转链接-->
				<navigator class="swiper-item" :url="item.targetUrl">
					<!-- 图片地址 短边完全显示 -->
					<image :src="item.imageUrl" mode="aspectFill" class="swiper-image"></image>
				</navigator>
			</swiper-item>
		</swiper>

		<!-- 内容区域 -->
		<view class="content">
			<!-- 自行筛选家教 -->
			<view class="section">
				<view class="section-title">
					<image class="fa-filter" src="/static/fonts/fa-filter.png"></image>
					<text>自行筛选家教</text>
				</view>

				<text class="section-content">在家教列表筛选，可以多联系几个人进行选择</text>

				<view class="options">
					<button class="option-btn home-btn" @click="handleHomeTutor">
						<image class="fa-home" src="/static/fonts/fa-home.png"></image>
						<text class="option-title">上门家教</text>
					</button>
					<button class="option-btn online-btn" @click="handleOnlineTutor">
						<image class="fa-laptop" src="/static/fonts/fa-laptop.png"></image>
						<text class="option-title">线上家教</text>
					</button>
				</view>
			</view>

			<!-- 让教员主动联系我 -->
			<view class="section" v-if="!userInfo || userInfo.userType === 'PARENT'">
				<view class="section-title">
					<image class="fa-bullhorn" src="/static/fonts/fa-bullhorn.png"></image>
					<text>让教员主动联系我</text>
				</view>

				<text class="section-content">发布需求，附近教员看到后联系您，可取消</text>

				<button class="action-btn" @click="handlePostRequest">
					<text>发需求</text>
				</button>
			</view>

			<!-- 家教信息 -->
			<view class="section" v-if="!userInfo || userInfo.userType === 'TEACHER'">
				<view class="section-title">
					<image class="fa-teacher" src="/static/fonts/fa-teacher.png"></image>
					<text>家教信息</text>
				</view>

				<text class="section-content">您需要编辑发布家教信息，才能被家长学员检索到</text>

				<button class="action-btn" @click="handlePostTutorInfo">
					<text>我的家教信息</text>
				</button>
			</view>

			<!-- 系统通知 -->
			<view class="section notification-section">
				<view class="section-title">
					<image class="fa-bell" src="/static/fonts/fa-bell.png"></image>
					<text>系统通知</text>
				</view>
				<view v-for="(notification, index) in notifications" :key="index" class="notification-item">
					<text class="notification-symbol">•</text>
					<text class="notification-content">{{ notification.message }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				// 轮播图数据列表
				swiperList: [],
				// 系统通知数据
				notifications: [{
						id: 1,
						message: '新功能上线：新增在线家教功能'
					},
					{
						id: 2,
						message: '系统维护：2025年7月10日00:00 - 02:00进行系统维护'
					},
					{
						id: 3,
						message: '活动通知：暑期家教优惠活动进行中'
					}
				],
				// 用户信息
				userInfo: null
			};
		},
		onLoad() {
			// 获取轮播图数据
			this.getSwiperList()
			// 获取用户信息
			this.getUserInfo()
		},
		onShow() {
			// 页面显示时重新获取用户信息
			this.getUserInfo()
		},
		methods: {
			// 获取用户信息
			getUserInfo() {
				try {
					const userInfo = uni.getStorageSync('userInfo')
					if (userInfo) {
						this.userInfo = userInfo
						console.log('用户信息:', this.userInfo)
					} else {
						console.log('未获取到用户信息')
						this.userInfo = null
					}
				} catch (e) {
					console.error('获取用户信息失败:', e)
					this.userInfo = null
				}
			},
			// 获取轮播图数据列表
			async getSwiperList() {
				try {
					// 发起请求
					const {
						data: res
					} = await uni.$http.get('/carousel/getActiveCarouselList')
					console.log(res)
					// 请求失败
					if (res.code !== 200) {
						return uni.$showMessage()
					}
					// 确保是数组
					if (!Array.isArray(res.data)) {
						console.error('返回数据不是数组:', res.data)
						return uni.$showMessage('数据格式错误!')
					}

					// 请求成功
					this.swiperList = res.data
					// console.log('swiperList:', this.swiperList)
					this.$forceUpdate()
					uni.$showMessage('轮播图加载成功!')

				} catch (error) {
					console.error('请求异常:', error)
					// 如果请求失败，使用默认轮播图数据
					this.swiperList = [{
							id: 1,
							imageUrl: '/static/c1.png',
							targetUrl: ''
						},
						{
							id: 2,
							imageUrl: '/static/c2.png',
							targetUrl: ''
						},
						{
							id: 3,
							imageUrl: '/static/c3.png',
							targetUrl: ''
						}
					]
					uni.$showMessage('网络错误，使用默认轮播图!')
				}
			},
			// 上门家教按钮点击事件
			handleHomeTutor() {
				// 跳转到家教菜单栏 查询添加为教学方式选择上门
				uni.switchTab({
					url: '/pages/tutor/tutor?type=home'
				});
			},
			// 线上家教按钮点击事件
			handleOnlineTutor() {
				// 跳转到家教菜单栏 查询添加为教学方式选择线上
				uni.switchTab({
					url: '/pages/tutor/tutor?type=online'
				});
			},
			// 发布需求按钮点击事件
			handlePostRequest() {
				// 检查用户是否登录
				if (!this.userInfo) {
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

				// 打开跳转到我的家教需求填写页面
				uni.navigateTo({
					url: '/subpackage/post_request/post_request'
				})
			},
			// 发布家教信息
			handlePostTutorInfo() {
				// 检查用户是否登录
				if (!this.userInfo) {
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

				// 打开跳转到家教信息填写页面
				uni.navigateTo({
					url: '/subpackage/post_tutor_info/post_tutor_info'
				})
			}
		}
	}
</script>

<style lang="scss">
	// 主容器
	.container {
		width: 100%;
		background: white;
		border-radius: 25rpx;
		overflow: hidden;
		position: relative;
	}

	// 轮播图容器区域
	.swiper-container {
		height: 330rpx;
		background: #f8f9fa;
	}

	.swiper-item {
		width: 100%;
		height: 100%;
		display: flex;
		justify-content: center;
		align-items: center;
		padding: 20rpx;
		box-sizing: border-box;
	}

	.swiper-image {
		width: 100%;
		height: 100%;
		border-radius: 20rpx;
	}

	// 内容区域
	.content {
		padding: 24rpx;
		background-color: #f5f5f5;
	}

	.section {
		background-color: #ffffff;
		border-radius: 12rpx;
		margin-bottom: 24rpx;
		padding: 24rpx;
		box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.1);
	}

	.section-title {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.section-title image {
		width: 32rpx;
		height: 32rpx;
		margin-right: 12rpx;
	}

	.section-title text {
		font-size: 28rpx;
		font-weight: bold;
		color: #333333;
	}

	.section-content {
		font-size: 24rpx;
		color: #666666;
		margin-bottom: 30rpx;
	}

	.options {
		display: flex;
		justify-content: space-between;
		flex-wrap: wrap;
		margin-top: 20rpx;
	}

	.option-btn {
		display: flex;
		flex-direction: column;
		align-items: center;
		width: 48%;
		padding: 16rpx;
		border: 1rpx solid #e0e0e0;
		border-radius: 8rpx;
		background-color: #f9f9f9;
		margin-bottom: 16rpx;
		cursor: pointer;
		text-align: center;
		transition: background-color 0.3s;
	}

	.option-btn:last-child {
		margin-right: 0;
	}

	.option-btn image {
		width: 32rpx;
		height: 32rpx;
	}

	.option-title {
		font-size: 20rpx;
		color: #333333;
	}

	.home-btn {
		background-color: #55ff7f; // 绿色
		color: white;
		border: none;
	}

	.online-btn {
		background-color: #ffff7f; // 黄色
		color: white;
		border: none;
	}

	.action-btn {
		background-color: #FF5722; // 橙色
		color: white;
		padding: 12rpx 24rpx;
		border-radius: 8rpx;
		text-align: center;
		font-size: 18rpx;
		cursor: pointer;
		margin-top: 16rpx;
		border: none;
		transition: background-color 0.3s;
	}

	.notification-section {
		background-color: #f0f8ff; // 浅蓝色背景
	}

	.notification-item {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.notification-symbol {
		font-weight: bold;
		font-size: 24rpx;
		color: blue;
		margin-right: 8rpx;
		display: flex;
		align-items: center;
	}

	.notification-content {
		font-size: 20rpx;
		color: #0000ff;
		display: flex;
		align-items: center;
	}

	// 媒体查询，适应不同屏幕尺寸
	@media (max-width: 500rpx) {
		.options {
			flex-direction: column;
		}

		.option-btn {
			width: 100%;
			margin-right: 0;
		}
	}
</style>