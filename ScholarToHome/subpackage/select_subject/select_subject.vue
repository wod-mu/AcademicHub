<template>
	<view class="subject-container">
		<!-- 选中标签区域 -->
		<view class="selected-tags">
			<view v-for="(tag, index) in selectedTags" :key="index" class="tag" @click="removeTag(index)">
				{{ tag.name }}
				<text class="close">×</text>
			</view>
		</view>
		<!-- 单选提示 -->
		<view class="selection-tip" v-if="selectionMode === 'single' && selectedTags.length > 0">
			该选择只能选择一个科目，如需更换请先取消当前选择
		</view>
		<!-- 科目选择区域 -->
		<view class="subject-selection">
			<!-- 科目分类侧边栏 -->
			<view class="sidebar">
				<view v-for="(category, index) in subjectList" :key="category.id"
					:class="['category', { active: active === index }]" @click="setActive(index)">
					{{ category.name }}
				</view>
			</view>
			<!-- 科目内容显示区 -->
			<view class="content">
				<view v-for="(subject, index) in activeSubjects" :key="subject.id"
					:class="['subject', { selected: selectedTags.some(tag => tag.id === subject.id) }]"
					@click="toggleSelect(subject)">
					{{ subject.name }}
				</view>
			</view>
		</view>
		<!-- 底部确认按钮 -->
		<view class="footer">
			<button class="confirm-btn" @click="confirmSelection">确认选择</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				// 当前设备屏幕高度
				windowHeight: 0,
				// 科目数据列表
				subjectList: [],
				// 当前选中的科目索引
				active: 0,
				// 当前选中的子科目列表
				activeSubjects: [],
				// 用户选中的标签列表
				selectedTags: [],
				// 存储key，根据来源页面决定
				storageKey: 'selectedSubjects', // 默认值
				// 来源页面标识
				source: '',
				// 选择模式：single-单选，multiple-多选
				selectionMode: 'multiple'
			};
		},
		onLoad(options) {
			// 获取来源参数，决定使用哪个存储key
			this.source = options.source || '';
			this.selectionMode = options.selection_mode || 'multiple';
			
			if (this.source === 'parent_demand') {
				this.storageKey = 'demandSelectedSubject';
			}
			
			console.log('当前来源:', this.source, '选择模式:', this.selectionMode, '使用的存储key:', this.storageKey);
			
			// 获取设备信息并设置屏幕高度
			const sysInfo = uni.getSystemInfoSync();
			this.windowHeight = sysInfo.windowHeight;

			// 获取科目列表数据
			this.getSubjectList();
			
			// 从存储中加载已选科目
			this.loadSelectedTags();
		},
		methods: {
			// 获取科目列表数据的方法
			async getSubjectList() {
				const {
					data: res
				} = await uni.$http.get('/subject/getSubjectList');

				if (res.code !== 200) {
					return uni.$showMessage('Failed to load subjects');
				}

				this.subjectList = res.data;
				this.activeSubjects = this.subjectList[this.active].children;
			},
			
			// 从存储中加载已选科目
			loadSelectedTags() {
				try {
					const storedData = uni.getStorageSync(this.storageKey);
					console.log('从存储加载的科目数据:', storedData, 'key:', this.storageKey);
					
					if (storedData) {
						// 处理不同的数据结构
						if (Array.isArray(storedData)) {
							this.selectedTags = storedData;
						} else if (typeof storedData === 'object' && storedData.id) {
							// 如果是单个对象，转为数组
							this.selectedTags = [storedData];
						} else {
							console.warn('存储的数据格式不正确:', storedData);
							this.selectedTags = [];
						}
					} else {
						this.selectedTags = [];
					}
					
					console.log('加载后的选中标签:', this.selectedTags);
				} catch (e) {
					console.error('加载已选科目失败:', e);
					this.selectedTags = [];
				}
			},
			
			// 设置当前选中的科目索引的方法
			setActive(index) {
				this.active = index;
				this.activeSubjects = this.subjectList[index].children;
			},
			
			// 切换选中标签的方法
			toggleSelect(subject) {
				if (this.selectionMode === 'single') {
					// 单选逻辑
					const index = this.selectedTags.findIndex(tag => tag.id === subject.id);
					if (index > -1) {
						// 如果已经选中，取消选择
						this.selectedTags.splice(index, 1);
						this.saveToStorage();
					} else {
						// 如果未选中，先清空所有选择，再添加当前科目
						if (this.selectedTags.length > 0) {
							uni.showModal({
								title: '提示',
								content: '家长需求只能选择一个科目，是否替换当前选择的科目？',
								success: (res) => {
									if (res.confirm) {
										this.selectedTags = [subject];
										this.saveToStorage();
									}
								}
							});
						} else {
							this.selectedTags = [subject];
							this.saveToStorage();
						}
					}
				} else {
					// 多选逻辑（教师信息页面）
					const index = this.selectedTags.findIndex(tag => tag.id === subject.id);
					if (index > -1) {
						this.selectedTags.splice(index, 1);
					} else {
						this.selectedTags.push(subject);
					}
					// 实时保存到存储
					this.saveToStorage();
				}
			},
			
			// 移除选中标签的方法
			removeTag(index) {
				this.selectedTags.splice(index, 1);
				// 实时保存到存储
				this.saveToStorage();
			},
			
			// 保存到本地存储
			saveToStorage() {
				try {
					let dataToSave;
					
					if (this.selectionMode === 'single') {
						// 单选模式：如果只有一个科目，直接存储单个对象；如果没有科目，存储null
						if (this.selectedTags.length === 1) {
							dataToSave = this.selectedTags[0];
						} else if (this.selectedTags.length === 0) {
							dataToSave = null;
						} else {
							// 不应该出现多个，但为了安全，取第一个
							console.warn('单选模式下出现了多个选中科目，取第一个');
							dataToSave = this.selectedTags[0];
						}
					} else {
						// 多选模式：直接存储数组
						dataToSave = this.selectedTags;
					}
					
					uni.setStorageSync(this.storageKey, dataToSave);
					console.log('保存科目到存储，key:', this.storageKey, '数据:', dataToSave);
				} catch (e) {
					console.error('保存科目失败:', e);
					uni.$showMessage('保存失败');
				}
			},
			
			// 确认选择并返回
			confirmSelection() {
				// 更新存储
				this.saveToStorage();
				console.log('确认选择，保存的科目:', this.selectedTags, 'key:', this.storageKey);
				// 返回上一页
				uni.navigateBack({
					delta: 1,
					success: () => {
						uni.$showMessage('科目选择已保存');
					}
				});
			}
		}
	}
</script>

<style lang="scss">
	.subject-container {
		display: flex;
		flex-direction: column;
		height: 100vh;

		.selected-tags {
			display: flex;
			flex-wrap: wrap;
			padding: 10rpx;
			background-color: #f9f9f9;
			border-bottom: 1rpx solid #ddd;
			width: 100%;
			box-sizing: border-box;

			.tag {
				display: flex;
				align-items: center;
				justify-content: center;
				padding: 5rpx 10rpx;
				margin: 5rpx;
				background-color: #55ffff;
				border-radius: 20rpx;
				cursor: pointer;

				.close {
					margin-left: 5rpx;
					cursor: pointer;
				}
			}
		}

		.selection-tip {
			padding: 10rpx 20rpx;
			background-color: #fff3cd;
			color: #856404;
			font-size: 24rpx;
			border-bottom: 1rpx solid #ffeaa7;
		}

		.subject-selection {
			display: flex;
			flex: 1;

			.sidebar {
				width: 20%;
				background-color: #f0f0f0;
				padding: 10rpx;
				box-sizing: border-box;
				transition: all 0.3s ease;

				.category {
					padding: 10rpx;
					cursor: pointer;
					margin-bottom: 5rpx;
					transition: background-color 0.3s ease;

					&.active {
						background-color: #fff;
						border-left: 5rpx solid #007bff;
					}
				}
			}

			.content {
				width: 80%;
				padding: 10rpx;
				box-sizing: border-box;
				display: flex;
				flex-direction: column;
				align-items: center;

				.subject {
					display: flex;
					align-items: center;
					justify-content: center;
					padding: 10rpx 20rpx;
					margin-bottom: 10rpx;
					cursor: pointer;
					border: 1rpx solid #ddd;
					border-radius: 20rpx;
					background-color: #f9f9f9;
					transition: all 0.3s ease;
					width: 90%;

					&:hover {
						background-color: #e0e0e0;
					}

					&.selected {
						background-color: #55ffff;
						border-color: #c3e6cb;
						color: #155724;
					}
				}
			}
		}
		
		.footer {
			padding: 20rpx;
			background-color: #fff;
			border-top: 1rpx solid #ddd;
			
			.confirm-btn {
				width: 100%;
				background-color: #00c853;
				color: white;
				border: none;
				border-radius: 40rpx;
				padding: 20rpx;
				font-size: 32rpx;
			}
		}
	}
</style>