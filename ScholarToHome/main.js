// 导入网络请求的依赖包 - 放在条件编译外部
import {
	$http
} from '@escook/request-miniprogram'

// 全局挂载 $http
uni.$http = $http
uni.$http.baseUrl = `http://localhost:8080`

// 请求拦截器
uni.$http.beforeRequest = function(options) {
	console.log(`请求拦截: ${options.method} ${options.url}`)

	// uni.request({
	// 	url: 'http://localhost:8080/user/token/verify',
	// 	method: 'GET',
	// 	header: {
	// 		'Authorization': token
	// 	},
	// 	success: (res) => {
	// 		console.log('保存家教信息响应:', res.data);

	// 		if (res.statusCode === 200) {
	// 			if (res.data.code === 200) {
	// 				const token = res.data.data;
	// 				if (token === 'Expired') {
	// 					//重新登入
	// 					uni.removeStorageSync('userInfo');
	// 					uni.removeStorageSync('token');
	// 				} else {
	// 					//刷新token
	// 					uni.setStorageSync('token',token);
	// 				}
	// 			} else {
	// 				uni.$showMessage('token认证失败');
	// 				reject(new Error('token认证失败'));
	// 			}
	// 		} else {
	// 			uni.$showMessage(`请求失败，状态码: ${res.statusCode}`);
	// 			reject(new Error(`请求失败，状态码: ${res.statusCode}`));
	// 		}
	// 	},
	// 	fail: (err) => {
	// 		console.error('token认证请求失败:', err);
	// 		uni.$showMessage('网络错误，请稍后重试');
	// 		reject(err);
	// 	},
	// })

	uni.showLoading({
		title: '数据加载中...',
		mask: true
	})
}

// 响应拦截器
uni.$http.afterRequest = function() {
	uni.hideLoading()
}

// 弹窗提示方法
uni.$showMessage = function(title = '数据请求失败!', duration = 1500) {
	uni.showToast({
		title,
		duration,
		icon: 'none'
	})
}

// #ifndef VUE3
import Vue from 'vue'
import App from './App'

Vue.config.productionTip = false

App.mpType = 'app'

const app = new Vue({
	...App
})
app.$mount()
// #endif

// #ifdef VUE3
import {
	createSSRApp
} from 'vue'
import App from './App.vue'
export function createApp() {
	const app = createSSRApp(App)
	return {
		app
	}
}
// #endif