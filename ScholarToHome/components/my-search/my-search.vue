<template>
	<view class="search-container">
		<view class="search-box">
			<uni-icons type="search" size="30"></uni-icons>
			<text class="placeholder">输入昵称,学校名,简介信息作为搜索词</text>
		</view>
	</view>
</template>

<script>
	export default {
		name: "my-search",
		data() {
			return {

			};
		}
	}
</script>

<style lang="scss">
	.search-container {
		height: 60rpx;
		background-color: #FFFFFF;
		display: flex;
		align-items: center;
		padding: 0 10rpx;

		.search-box {
			height: 50rpx;
			background-color: #d1d1d1;
			border-radius: 25rpx;
			width: 100%;
			display: flex;
			justify-content: center;
			align-items: center;
		}

		.placeholder {
			font-size: 20rpx;
			font-style: inherit;
			margin-left: 5rpx;
		}
	}
</style>