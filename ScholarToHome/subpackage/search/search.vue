<template>
	<view>
		<view class="search-box">
			<uni-search-bar :focus="true" :radius="100" bgColor="#FFFFFF" cancelButton="none"
				@input="input" placeholder="可输入昵称、科目、简介等信息为关键词搜索"></uni-search-bar>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {

			};
		},
		onLoad() {

		},
		methods: {
			input(e) {
				console.log(e)
			},
		}
	}
</script>

<style lang="scss">
	.search-box {
		position: sticky;
		top: 0;
		z-index: 999;
	}
</style>