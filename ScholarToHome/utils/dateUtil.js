// utils/dateUtil.js

/**
 * 格式化日期时间
 * @param {Date|string|number} date - 日期对象或时间戳
 * @param {boolean} full - 是否显示完整格式
 * @returns {string} 格式化后的时间字符串
 */
export function formatMessageTime(date, full = false) {
	if (!date) return ''

	const d = new Date(date)
	const now = new Date()

	// 判断是否是同一天
	const isSameDay = (d1, d2) => {
		return d1.getFullYear() === d2.getFullYear() &&
			d1.getMonth() === d2.getMonth() &&
			d1.getDate() === d2.getDate()
	}

	// 判断是否是昨天
	const isYesterday = (d) => {
		const yesterday = new Date(now)
		yesterday.setDate(now.getDate() - 1)
		return isSameDay(d, yesterday)
	}

	// 判断是否是同一年
	const isSameYear = (d1, d2) => {
		return d1.getFullYear() === d2.getFullYear()
	}

	const year = d.getFullYear()
	const month = d.getMonth() + 1
	const day = d.getDate()
	const hours = d.getHours()
	const minutes = d.getMinutes().toString().padStart(2, '0')

	if (full) {
		// 完整时间显示
		if (isSameDay(d, now)) {
			return `今天 ${hours}:${minutes}`
		} else if (isYesterday(d)) {
			return `昨天 ${hours}:${minutes}`
		} else if (isSameYear(d, now)) {
			return `${month}月${day}日 ${hours}:${minutes}`
		} else {
			return `${year}年${month}月${day}日 ${hours}:${minutes}`
		}
	} else {
		// 简短时间显示
		return `${hours}:${minutes}`
	}
}

/**
 * 格式化时间差
 * @param {Date|string|number} date - 日期对象或时间戳
 * @returns {string} 相对时间字符串
 */
export function formatRelativeTime(date) {
	if (!date) return ''

	const d = new Date(date)
	const now = new Date()
	const diff = now - d

	const minute = 60 * 1000
	const hour = 60 * minute
	const day = 24 * hour
	const week = 7 * day

	if (diff < minute) {
		return '刚刚'
	} else if (diff < hour) {
		const minutes = Math.floor(diff / minute)
		return `${minutes}分钟前`
	} else if (diff < day) {
		const hours = Math.floor(diff / hour)
		return `${hours}小时前`
	} else if (diff < week) {
		const days = Math.floor(diff / day)
		return `${days}天前`
	} else {
		return formatMessageTime(d, true)
	}
}

/**
 * 获取日期部分
 * @param {Date|string|number} date - 日期对象或时间戳
 * @returns {string} 日期部分
 */
export function getDatePart(date) {
	if (!date) return ''

	const d = new Date(date)
	const year = d.getFullYear()
	const month = d.getMonth() + 1
	const day = d.getDate()

	return `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}`
}

/**
 * 获取时间部分
 * @param {Date|string|number} date - 日期对象或时间戳
 * @returns {string} 时间部分
 */
export function getTimePart(date) {
	if (!date) return ''

	const d = new Date(date)
	const hours = d.getHours().toString().padStart(2, '0')
	const minutes = d.getMinutes().toString().padStart(2, '0')
	const seconds = d.getSeconds().toString().padStart(2, '0')

	return `${hours}:${minutes}:${seconds}`
}

/**
 * 格式化录音时间
 * @param {number} seconds - 秒数
 * @returns {string} 格式化的时间字符串
 */
export function formatRecordingTime(seconds) {
	const mins = Math.floor(seconds / 60)
	const secs = seconds % 60
	return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

export default {
	formatMessageTime,
	formatRelativeTime,
	getDatePart,
	getTimePart,
	formatRecordingTime
}