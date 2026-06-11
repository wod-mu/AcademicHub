<template>
	<view class="chat-page">
		<!-- 消息列表 -->
		<scroll-view class="message-list" scroll-y="true" :scroll-top="scrollTop" @scrolltoupper="loadMoreMessages">
			<!-- 加载更多提示 -->
			<view v-if="loadingMore" class="load-more-tip">
				<text>加载中...</text>
			</view>

			<view class="messages-container">
				<view v-for="(message, index) in messages" :key="message.messageId" class="message-item" :class="{ 
            'own': message.isOwn, 
            'withdraw': message.isWithdraw,
            'system': message.msgType === 3
          }">
					<!-- 时间分隔线 -->
					<view v-if="showTimeDivider(message, index)" class="time-divider">
						<text>{{ formatMessageTime(message.createTime, true) }}</text>
					</view>

					<!-- 系统消息 -->
					<view v-if="message.msgType === 3" class="system-message">
						<text>{{ message.content }}</text>
					</view>

					<!-- 普通消息 -->
					<view v-else class="message-content-wrapper">
						<!-- 对方消息 -->
						<view v-if="!message.isOwn" class="message-left">
							<image :src="currentSession.otherUserAvatar || '/static/images/default-avatar.png'"
								class="avatar" mode="aspectFill" />
							<view class="message-bubble-wrapper">
								<view class="message-bubble">
									<text v-if="message.msgType === 1" class="text-content">
										{{ message.isWithdraw ? '消息已撤回' : message.content }}
									</text>
									<image v-else-if="message.msgType === 2" :src="message.content"
										class="image-content" mode="widthFix" @click="previewImage(message.content)" />
								</view>
								<view class="message-time">
									{{ formatMessageTime(message.createTime) }}
								</view>
							</view>
						</view>

						<!-- 自己发送的消息 -->
						<view v-else class="message-right">
							<view class="message-bubble-wrapper">
								<view class="message-bubble">
									<text v-if="message.msgType === 1" class="text-content">
										{{ message.isWithdraw ? '消息已撤回' : message.content }}
									</text>
									<image v-else-if="message.msgType === 2" :src="message.content"
										class="image-content" mode="widthFix" @click="previewImage(message.content)" />
								</view>
								<view class="message-status">
									<text class="message-time">
										{{ formatMessageTime(message.createTime) }}
									</text>
									<text v-if="message.isRead" class="read-status">已读</text>
									<text v-else class="read-status sending" v-if="message.sending">发送中</text>
									<text v-else class="read-status sending" v-if="message.sendFailed">发送失败</text>
								</view>
							</view>
							<image :src="currentUser.avatarUrl || '/static/tab_icons/mine-active.png'" class="avatar"
								mode="aspectFill" />
						</view>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 输入区域 -->
		<view class="input-area">
			<!-- 表情选择 -->
			<view v-if="showEmojiPicker" class="emoji-picker">
				<scroll-view class="emoji-scroll" scroll-y="true">
					<view class="emoji-list">
						<text v-for="emoji in emojis" :key="emoji" class="emoji-item" @click="addEmoji(emoji)">
							{{ emoji }}
						</text>
					</view>
				</scroll-view>
			</view>

			<view class="input-container">
				<view class="input-box">
					<input class="message-input" v-model="inputMessage" placeholder="输入消息..." :focus="inputFocus"
						@focus="onInputFocus" @blur="onInputBlur" confirm-type="send" @confirm="sendMessage" />
					<text class="iconfont icon-emoji" @click="toggleEmoji"></text>
				</view>

				<!-- 动态切换按钮 -->
				<view class="action-btn" @click="handleActionBtnClick">
					<text v-if="inputMessage.trim()" class="iconfont icon-send send-btn"></text>
					<text v-else class="iconfont icon-plus plus-btn"></text>
				</view>
			</view>
		</view>

		<!-- 重试发送模态框 -->
		<view v-if="showRetryModal" class="modal-mask">
			<view class="modal-content">
				<view class="modal-header">
					<text>消息发送失败</text>
				</view>
				<view class="modal-body">
					<text>是否重新发送？</text>
				</view>
				<view class="modal-footer">
					<text class="modal-btn cancel" @click="cancelRetry">取消</text>
					<text class="modal-btn confirm" @click="confirmRetry">重试</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				// 当前会话信息
				currentSession: {
					sessionId: null,
					otherUserId: null,
					otherUserName: '',
					otherUserAvatar: ''
				},
				// 当前用户信息
				currentUser: {
					id: null,
					nickname: '',
					avatarUrl: '',
					userType: ''
				},
				// 消息列表
				messages: [],
				// 输入相关
				inputMessage: '',
				inputFocus: false,
				showEmojiPicker: false,
				// 分页相关
				pageNum: 1,
				pageSize: 20,
				hasMore: true,
				loadingMore: false,
				scrollTop: 0,
				// 轮询相关
				pollingTimer: null,
				pollingInterval: 3000, // 3秒轮询一次
				isPolling: false,
				// 重试相关
				failedMessages: [],
				showRetryModal: false,
				retryMessage: null,
				// 表情列表
				emojis: [
					'😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣', '😊', '😇',
					'🙂', '🙃', '😉', '😌', '😍', '🥰', '😘', '😗', '😙', '😚',
					'😋', '😛', '😝', '😜', '🤪', '🤨', '🧐', '🤓', '😎', '🤩',
					'🥳', '😏', '😒', '😞', '😔', '😟', '😕', '🙁', '☹️', '😣',
					'😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😠', '😡', '🤬'
				]
			}
		},

		onLoad(options) {
			console.log('聊天页面参数:', options)
			// 解码URL编码的参数
			if (options.otherUserName) {
				options.otherUserName = decodeURIComponent(options.otherUserName)
			}
			if (options.otherUserAvatar) {
				options.otherUserAvatar = decodeURIComponent(options.otherUserAvatar)
			}
			this.initChat(options)
		},

		onShow() {
			// 页面显示时开始轮询
			this.startPolling()
		},

		onHide() {
			// 页面隐藏时停止轮询
			this.stopPolling()
		},

		onUnload() {
			// 页面卸载时停止轮询
			this.stopPolling()
		},

		onPullDownRefresh() {
			// 下拉刷新
			this.refreshMessages()
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 1000)
		},

		methods: {
			// 初始化聊天
			async initChat(options) {
				try {
					// 获取当前用户信息
					const userInfo = uni.getStorageSync('userInfo')
					if (!userInfo) {
						uni.showModal({
							title: '提示',
							content: '请先登录',
							success: (res) => {
								if (res.confirm) {
									uni.navigateTo({
										url: '/pages/login/login'
									})
								} else {
									uni.navigateBack()
								}
							}
						})
						return
					}
					this.currentUser = userInfo

					// 设置会话信息
					this.currentSession = {
						sessionId: options.sessionId,
						otherUserId: options.otherUserId || options.teacherId,
						otherUserName: options.otherUserName || '用户',
						otherUserAvatar: options.otherUserAvatar || ''
					}

					// 如果只有sessionId，需要加载会话信息
					if (this.currentSession.sessionId && !this.currentSession.otherUserId) {
						await this.loadSessionInfo()
					} else if (this.currentSession.otherUserId && !this.currentSession.sessionId) {
						// 如果有userId但没有sessionId，打开会话
						await this.openSession(this.currentSession.otherUserId)
					} else {
						// 两者都有，直接加载消息
						await this.loadMessages()
					}

				} catch (error) {
					console.error('初始化聊天失败:', error)
					uni.showToast({
						title: '初始化失败',
						icon: 'none'
					})
					uni.navigateBack()
				}
			},

			// 打开会话
			async openSession(userId) {
				try {
					uni.showLoading({
						title: '加载中...'
					})

					const token = uni.getStorageSync('token')
					const res = await uni.request({
						url: `http://localhost:8080/chat/session/open/${userId}`,
						method: 'GET',
						header: {
							'Authorization': token
						}
					})

					uni.hideLoading()

					if (res.data.code === 200) {
						const chatDetail = res.data.data
						// 设置会话信息
						this.currentSession.sessionId = chatDetail.sessionInfo.sessionId
						this.currentSession.otherUserId = chatDetail.sessionInfo.otherUserId
						this.currentSession.otherUserName = chatDetail.sessionInfo.otherUserNickname
						this.currentSession.otherUserAvatar = chatDetail.sessionInfo.otherUserAvatar

						// 处理消息列表
						this.handleMessages(chatDetail.messageList)

						// 设置是否有更多消息
						this.hasMore = chatDetail.hasMore || false

						// 滚动到底部
						this.$nextTick(() => {
							this.scrollToBottom()
						})
					} else {
						throw new Error(res.data.message || '打开会话失败')
					}
				} catch (error) {
					uni.hideLoading()
					throw error
				}
			},

			// 加载会话信息
			async loadSessionInfo() {
				try {
					const token = uni.getStorageSync('token')
					const res = await uni.request({
						url: 'http://localhost:8080/chat/sessions',
						method: 'GET',
						header: {
							'Authorization': token
						}
					})

					if (res.data.code === 200) {
						const sessions = res.data.data || []
						const session = sessions.find(s => s.sessionId == this.currentSession.sessionId)

						if (session) {
							this.currentSession.otherUserId = session.otherUserId
							this.currentSession.otherUserName = session.otherUserNickname
							this.currentSession.otherUserAvatar = session.otherUserAvatar

							// 加载消息
							await this.loadMessages()
						} else {
							throw new Error('会话不存在')
						}
					}
				} catch (error) {
					console.error('加载会话信息失败:', error)
					throw error
				}
			},

			// 处理消息列表
			handleMessages(messageList) {
				if (!messageList || messageList.length === 0) {
					this.messages = []
					return
				}

				// 处理消息显示方向
				const processedMessages = messageList.map(msg => {
					// 如果是自己发送的消息，显示在右边
					if (msg.senderId == this.currentUser.id) {
						return {
							...msg,
							id: msg.messageId, // 为了兼容之前的代码
							isOwn: true
						}
					} else {
						// 对方发送的消息，显示在左边
						return {
							...msg,
							id: msg.messageId, // 为了兼容之前的代码
							isOwn: false
						}
					}
				})

				this.messages = processedMessages
			},

			// 加载消息列表
			async loadMessages() {
				if (!this.currentSession.sessionId) return

				this.loadingMore = true

				try {
					const token = uni.getStorageSync('token')
					const res = await uni.request({
						url: 'http://localhost:8080/chat/session/open/' + this.currentSession.otherUserId,
						method: 'GET',
						header: {
							'Authorization': token
						}
					})

					console.log('加载消息响应:', res)

					if (res.data.code === 200) {
						const chatDetail = res.data.data

						// 更新会话信息
						this.currentSession.sessionId = chatDetail.sessionInfo.sessionId
						this.currentSession.otherUserId = chatDetail.sessionInfo.otherUserId
						this.currentSession.otherUserName = chatDetail.sessionInfo.otherUserNickname
						this.currentSession.otherUserAvatar = chatDetail.sessionInfo.otherUserAvatar

						// 处理消息列表
						if (this.pageNum === 1) {
							this.handleMessages(chatDetail.messageList)
						} else {
							// 加载更多消息时，将新消息添加到前面
							const newMessages = chatDetail.messageList || []
							const processedNewMessages = newMessages.map(msg => {
								if (msg.senderId == this.currentUser.id) {
									return {
										...msg,
										id: msg.messageId,
										isOwn: true
									}
								} else {
									return {
										...msg,
										id: msg.messageId,
										isOwn: false
									}
								}
							})

							this.messages = [...processedNewMessages, ...this.messages]
						}

						this.hasMore = chatDetail.hasMore || false

						// 滚动到底部（只有第一页时）
						if (this.pageNum === 1) {
							this.$nextTick(() => {
								this.scrollToBottom()
							})
						}
					} else {
						console.error('加载消息失败:', res.data.message)
					}
				} catch (error) {
					console.error('加载消息失败:', error)
				} finally {
					this.loadingMore = false
				}
			},

			// 轮询新消息（需要后端提供专门的接口）
			async pollNewMessages() {
				if (!this.currentSession.sessionId || this.isPolling) return

				this.isPolling = true

				try {
					// 如果没有最后一条消息，不轮询
					if (this.messages.length === 0) {
						return
					}

					const token = uni.getStorageSync('token')
					const lastMessage = this.messages[this.messages.length - 1]
					const lastMessageTime = new Date(lastMessage.createTime).getTime()

					// 这里需要后端提供专门的轮询接口
					// 暂时先重新加载整个消息列表
					const res = await uni.request({
						url: 'http://localhost:8080/chat/session/open/' + this.currentSession.otherUserId,
						method: 'GET',
						header: {
							'Authorization': token
						}
					})

					if (res.data.code === 200) {
						const chatDetail = res.data.data
						const newMessages = chatDetail.messageList || []

						if (newMessages.length > 0) {
							// 找出真正的新消息（时间在最后一条消息之后的消息）
							const realNewMessages = newMessages.filter(msg => {
								const msgTime = new Date(msg.createTime).getTime()
								return msgTime > lastMessageTime
							})

							if (realNewMessages.length > 0) {
								console.log('收到新消息:', realNewMessages)
								// 处理新消息
								const processedMessages = realNewMessages.map(msg => {
									if (msg.senderId == this.currentUser.id) {
										return {
											...msg,
											id: msg.messageId,
											isOwn: true
										}
									} else {
										return {
											...msg,
											id: msg.messageId,
											isOwn: false
										}
									}
								})

								// 添加到消息列表
								this.messages = [...this.messages, ...processedMessages]

								// 如果用户在当前页面，滚动到底部
								if (!this.isScrolledUp()) {
									this.$nextTick(() => {
										this.scrollToBottom()
									})
								}
							}
						}
					}
				} catch (error) {
					console.error('轮询新消息失败:', error)
				} finally {
					this.isPolling = false
				}
			},

			// 获取最后一条消息的时间
			getLastMessageTime() {
				if (this.messages.length === 0) {
					return new Date().getTime() - 24 * 60 * 60 * 1000 // 如果没有消息，返回24小时前
				}
				const lastMessage = this.messages[this.messages.length - 1]
				return new Date(lastMessage.createTime).getTime()
			},

			// 判断是否向上滚动
			isScrolledUp() {
				// 这里需要根据实际情况判断，简单返回false
				return false
			},

			// 开始轮询
			startPolling() {
				this.stopPolling()
				this.pollingTimer = setInterval(() => {
					this.pollNewMessages()
				}, this.pollingInterval)
			},

			// 停止轮询
			stopPolling() {
				if (this.pollingTimer) {
					clearInterval(this.pollingTimer)
					this.pollingTimer = null
				}
			},

			// 加载更多消息
			loadMoreMessages() {
				if (this.hasMore && !this.loadingMore) {
					this.pageNum++
					this.loadMessages()
				}
			},

			// 刷新消息
			refreshMessages() {
				this.pageNum = 1
				this.hasMore = true
				this.loadMessages()
			},

			// 发送消息
			async sendMessage() {
				if (!this.inputMessage.trim()) return

				const messageContent = this.inputMessage.trim()
				this.inputMessage = ''
				this.inputFocus = false
				this.showEmojiPicker = false

				// 创建临时消息
				const tempMessage = {
					messageId: `temp_${Date.now()}`,
					sessionId: this.currentSession.sessionId,
					senderId: this.currentUser.id,
					receiverId: this.currentSession.otherUserId,
					msgType: 1,
					content: messageContent,
					isWithdraw: false,
					isRead: false,
					createTime: new Date(),
					isOwn: true,
					sending: true,
					sendFailed: false
				}

				// 添加临时消息到列表
				this.messages.push(tempMessage)
				this.scrollToBottom()

				try {
					// 构建消息对象
					const messageData = {
						sessionId: this.currentSession.sessionId,
						senderId: this.currentUser.id,
						receiverId: this.currentSession.otherUserId,
						msgType: 1,
						content: messageContent
					}

					console.log('发送消息数据:', messageData)

					// 通过HTTP接口发送消息
					const result = await this.sendMessageByHttp(messageData)

					console.log('发送消息结果:', result)

					// 找到临时消息并替换为真实消息
					const tempIndex = this.messages.findIndex(msg => msg.messageId === tempMessage.messageId)
					if (tempIndex !== -1) {
						this.messages[tempIndex] = {
							...result,
							id: result.messageId, // 兼容字段
							isOwn: true
						}
					}

					// 如果是自己给自己发消息，同时显示一条在左边
					if (this.currentUser.id == this.currentSession.otherUserId) {
						const receivedMessage = {
							...result,
							messageId: result.messageId + '_received',
							id: result.messageId + '_received',
							isOwn: false
						}
						setTimeout(() => {
							this.messages.push(receivedMessage)
							this.scrollToBottom()
						}, 100)
					}

				} catch (error) {
					console.error('发送消息失败:', error)

					// 标记发送失败
					const failIndex = this.messages.findIndex(msg => msg.messageId === tempMessage.messageId)
					if (failIndex !== -1) {
						this.messages[failIndex] = {
							...this.messages[failIndex],
							sending: false,
							sendFailed: true
						}
					}

					// 添加到失败消息列表
					this.failedMessages.push({
						message: tempMessage,
						data: {
							sessionId: this.currentSession.sessionId,
							senderId: this.currentUser.id,
							receiverId: this.currentSession.otherUserId,
							msgType: 1,
							content: messageContent
						}
					})

					// 显示重试弹窗
					this.retryMessage = tempMessage
					this.showRetryModal = true
				}
			},

			// 通过HTTP发送消息
			async sendMessageByHttp(messageData) {
				const token = uni.getStorageSync('token')
				const res = await uni.request({
					url: 'http://localhost:8080/chat/message/send',
					method: 'POST',
					header: {
						'Authorization': token,
						'Content-Type': 'application/json'
					},
					data: messageData
				})

				console.log('发送消息接口响应:', res)

				if (res.data.code !== 200) {
					throw new Error(res.data.message || '发送失败')
				}

				return res.data.data
			},

			// 重试发送失败的消息
			async retrySendMessage() {
				if (!this.retryMessage) return

				const failIndex = this.failedMessages.findIndex(item =>
					item.message.messageId === this.retryMessage.messageId
				)

				if (failIndex === -1) return

				const {
					data
				} = this.failedMessages[failIndex]

				try {
					// 更新消息状态为发送中
					const messageIndex = this.messages.findIndex(msg =>
						msg.messageId === this.retryMessage.messageId
					)
					if (messageIndex !== -1) {
						this.messages[messageIndex] = {
							...this.messages[messageIndex],
							sending: true,
							sendFailed: false
						}
					}

					// 重新发送
					const result = await this.sendMessageByHttp(data)

					console.log('重试发送结果:', result)

					// 替换为真实消息
					if (messageIndex !== -1) {
						this.messages[messageIndex] = {
							...result,
							id: result.messageId,
							isOwn: true
						}
					}

					// 从失败列表中移除
					this.failedMessages.splice(failIndex, 1)

					this.showRetryModal = false
					this.retryMessage = null

				} catch (error) {
					console.error('重试发送失败:', error)
					uni.showToast({
						title: '发送失败',
						icon: 'none'
					})
				}
			},

			// 取消重试
			cancelRetry() {
				this.showRetryModal = false
				this.retryMessage = null
			},

			// 确认重试
			confirmRetry() {
				this.retrySendMessage()
			},

			// 选择图片
			chooseImage() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						this.uploadImage(res.tempFilePaths[0])
					}
				})
			},

			// 上传图片
			async uploadImage(tempFilePath) {
				uni.showLoading({
					title: '上传中...'
				})

				try {
					const token = uni.getStorageSync('token')
					const uploadRes = await uni.uploadFile({
						url: 'http://localhost:8080/upload/image',
						filePath: tempFilePath,
						name: 'file',
						header: {
							'Authorization': token
						}
					})

					const res = JSON.parse(uploadRes.data)
					if (res.code === 200) {
						// 创建临时图片消息
						const tempMessage = {
							messageId: `temp_img_${Date.now()}`,
							sessionId: this.currentSession.sessionId,
							senderId: this.currentUser.id,
							receiverId: this.currentSession.otherUserId,
							msgType: 2,
							content: res.data.url,
							isWithdraw: false,
							isRead: false,
							createTime: new Date(),
							isOwn: true,
							sending: true,
							sendFailed: false
						}

						// 添加临时消息
						this.messages.push(tempMessage)
						this.scrollToBottom()

						// 发送图片消息
						const messageData = {
							sessionId: this.currentSession.sessionId,
							senderId: this.currentUser.id,
							receiverId: this.currentSession.otherUserId,
							msgType: 2,
							content: res.data.url
						}

						console.log('发送图片消息数据:', messageData)

						const result = await this.sendMessageByHttp(messageData)

						console.log('发送图片消息结果:', result)

						// 替换为真实消息
						const tempIndex = this.messages.findIndex(msg => msg.messageId === tempMessage.messageId)
						if (tempIndex !== -1) {
							this.messages[tempIndex] = {
								...result,
								id: result.messageId,
								isOwn: true
							}
						}

						// 如果是自己给自己发消息，同时显示一条在左边
						if (this.currentUser.id == this.currentSession.otherUserId) {
							const receivedMessage = {
								...result,
								messageId: result.messageId + '_received',
								id: result.messageId + '_received',
								isOwn: false
							}
							setTimeout(() => {
								this.messages.push(receivedMessage)
								this.scrollToBottom()
							}, 100)
						}

					} else {
						uni.showToast({
							title: '上传失败',
							icon: 'none'
						})
					}
				} catch (error) {
					console.error('上传图片失败:', error)
					uni.showToast({
						title: '上传失败',
						icon: 'none'
					})
				} finally {
					uni.hideLoading()
				}
			},

			// 预览图片
			previewImage(url) {
				uni.previewImage({
					urls: [url],
					current: 0
				})
			},

			// 滚动到底部
			scrollToBottom() {
				this.$nextTick(() => {
					this.scrollTop = 999999
				})
			},

			// 显示时间分隔线
			showTimeDivider(message, index) {
				if (index === 0) return true

				const currentTime = new Date(message.createTime)
				const prevTime = new Date(this.messages[index - 1].createTime)

				return currentTime.getTime() - prevTime.getTime() > 5 * 60 * 1000 // 5分钟
			},

			// 格式化消息时间
			formatMessageTime(time, full = false) {
				if (!time) return ''

				const date = new Date(time)
				const now = new Date()

				if (full) {
					// 完整时间显示
					const month = date.getMonth() + 1
					const day = date.getDate()
					const hours = date.getHours()
					const minutes = date.getMinutes()
					return `${month}月${day}日 ${hours}:${minutes.toString().padStart(2, '0')}`
				} else {
					// 简短时间显示
					const hours = date.getHours()
					const minutes = date.getMinutes()
					return `${hours}:${minutes.toString().padStart(2, '0')}`
				}
			},

			// 表情相关方法
			toggleEmoji() {
				this.showEmojiPicker = !this.showEmojiPicker
				if (this.showEmojiPicker) {
					this.inputFocus = false
				}
			},

			addEmoji(emoji) {
				this.inputMessage += emoji
				this.showEmojiPicker = false
				this.inputFocus = true
			},

			// 输入框焦点处理
			onInputFocus() {
				this.showEmojiPicker = false
			},

			onInputBlur() {
				// 延迟隐藏键盘，避免表情选择器闪烁
				setTimeout(() => {
					this.inputFocus = false
				}, 100)
			},

			// 处理动作按钮点击
			handleActionBtnClick() {
				if (this.inputMessage.trim()) {
					// 有文字时发送消息
					this.sendMessage()
				} else {
					// 无文字时选择图片
					this.chooseImage()
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.chat-page {
		height: 100vh;
		display: flex;
		flex-direction: column;
		background-color: #f5f5f5;
		position: relative;
	}

	// 消息列表样式
	.message-list {
		flex: 1;
		overflow: hidden;
		background-color: #f5f5f5;
	}

	.load-more-tip {
		text-align: center;
		padding: 20rpx;
		font-size: 24rpx;
		color: #999;
	}

	.messages-container {
		padding: 20rpx;
	}

	// 时间分隔线
	.time-divider {
		text-align: center;
		margin: 40rpx 0;

		text {
			background: rgba(0, 0, 0, 0.1);
			color: #666;
			padding: 8rpx 20rpx;
			border-radius: 20rpx;
			font-size: 22rpx;
		}
	}

	// 系统消息
	.system-message {
		text-align: center;
		margin: 20rpx 0;

		text {
			background: rgba(0, 0, 0, 0.1);
			color: #666;
			padding: 8rpx 20rpx;
			border-radius: 20rpx;
			font-size: 24rpx;
		}
	}

	// 消息项
	.message-item {
		margin-bottom: 30rpx;
	}

	.message-content-wrapper {
		display: flex;
	}

	// 对方消息（显示在左边）
	.message-left {
		display: flex;
		align-items: flex-start;
		justify-content: flex-start;
		width: 100%;

		.avatar {
			width: 80rpx;
			height: 80rpx;
			border-radius: 50%;
			margin-right: 20rpx;
			flex-shrink: 0;
		}

		.message-bubble-wrapper {
			max-width: 60%;
			min-width: 0;
			position: relative;

			.message-bubble {
				background: #ffffff;
				padding: 16rpx 20rpx;
				border-radius: 12rpx;
				font-size: 32rpx;
				line-height: 1.4;
				word-break: break-word;
				box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
				position: relative;

				// 左侧小三角形
				&::before {
					content: '';
					position: absolute;
					left: -16rpx;
					top: 16rpx;
					width: 0;
					height: 0;
					border-top: 10rpx solid transparent;
					border-bottom: 10rpx solid transparent;
					border-right: 16rpx solid #ffffff;
				}
			}

			.image-content {
				max-width: 100%;
				border-radius: 12rpx;
				box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
			}

			.message-time {
				font-size: 22rpx;
				color: #999;
				margin-top: 8rpx;
				padding-left: 10rpx;
			}
		}
	}

	// 自己发送的消息（显示在右边）
	.message-right {
		display: flex;
		align-items: flex-start;
		justify-content: flex-end;
		width: 100%;

		.avatar {
			width: 80rpx;
			height: 80rpx;
			border-radius: 50%;
			margin-left: 20rpx;
			flex-shrink: 0;
		}

		.message-bubble-wrapper {
			max-width: 60%;
			min-width: 0;
			position: relative;

			.message-bubble {
				background: #95ec69;
				padding: 16rpx 20rpx;
				border-radius: 12rpx;
				font-size: 32rpx;
				line-height: 1.4;
				word-break: break-word;
				box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
				position: relative;

				// 右侧小三角形
				&::after {
					content: '';
					position: absolute;
					right: -16rpx;
					top: 16rpx;
					width: 0;
					height: 0;
					border-top: 10rpx solid transparent;
					border-bottom: 10rpx solid transparent;
					border-left: 16rpx solid #95ec69;
				}
			}

			.image-content {
				max-width: 100%;
				border-radius: 12rpx;
				box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
			}

			.message-status {
				display: flex;
				align-items: center;
				justify-content: flex-end;
				margin-top: 8rpx;

				.message-time {
					font-size: 22rpx;
					color: #999;
					margin-right: 8rpx;
				}

				.read-status {
					font-size: 22rpx;
					color: #95ec69;

					&.sending {
						color: #666;
					}
				}
			}
		}
	}

	// 输入区域样式
	.input-area {
		background: #ffffff;
		border-top: 1rpx solid #e0e0e0;
		padding-bottom: env(safe-area-inset-bottom);
	}

	.emoji-picker {
		height: 400rpx;
		background: #f9f9f9;
		border-bottom: 1rpx solid #e0e0e0;
	}

	.emoji-scroll {
		height: 100%;
	}

	.emoji-list {
		display: flex;
		flex-wrap: wrap;
		padding: 20rpx;
	}

	.emoji-item {
		font-size: 50rpx;
		width: 80rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin: 10rpx;
		border-radius: 10rpx;
		transition: background-color 0.2s;

		&:active {
			background-color: #e0e0e0;
		}
	}

	.input-container {
		display: flex;
		align-items: center;
		padding: 20rpx 30rpx;
		min-height: 100rpx;

		.input-box {
			flex: 1;
			display: flex;
			align-items: center;
			background: #f5f5f5;
			border-radius: 40rpx;
			padding: 0 20rpx;
			margin-right: 20rpx;
			height: 80rpx;

			.message-input {
				flex: 1;
				padding: 20rpx 0;
				font-size: 32rpx;
				max-height: 120rpx;
				min-height: 60rpx;
			}

			.icon-emoji {
				font-size: 44rpx;
				color: #666;
				padding: 10rpx;
			}
		}

		.action-btn {
			width: 80rpx;
			height: 80rpx;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			background: #07C160;

			.send-btn,
			.plus-btn {
				font-size: 44rpx;
				color: white;
			}

			.plus-btn {
				font-size: 50rpx;
			}
		}
	}

	// 重试模态框
	.modal-mask {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 1000;
	}

	.modal-content {
		width: 600rpx;
		background: white;
		border-radius: 20rpx;
		overflow: hidden;
	}

	.modal-header {
		padding: 40rpx 30rpx 20rpx;
		text-align: center;
		font-size: 36rpx;
		font-weight: bold;
	}

	.modal-body {
		padding: 20rpx 30rpx;
		text-align: center;
		font-size: 32rpx;
		color: #666;
	}

	.modal-footer {
		display: flex;
		border-top: 1rpx solid #e0e0e0;
	}

	.modal-btn {
		flex: 1;
		text-align: center;
		padding: 30rpx;
		font-size: 32rpx;

		&.cancel {
			color: #666;
			border-right: 1rpx solid #e0e0e0;
		}

		&.confirm {
			color: #07C160;
			font-weight: bold;
		}
	}

	// 图标字体
	.iconfont {
		font-family: "iconfont" !important;
		font-size: inherit;
		font-style: normal;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
	}

	.icon-emoji:before {
		content: "😊";
	}

	.icon-plus:before {
		content: "+";
	}

	.icon-send:before {
		content: "➤";
	}
</style>