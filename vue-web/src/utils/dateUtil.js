import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn' // 导入中文语言包
import relativeTime from 'dayjs/plugin/relativeTime' // 导入相对时间插件

// 配置 day.js
dayjs.locale('zh-cn') // 使用中文
dayjs.extend(relativeTime) // 使用相对时间插件

// 默认格式化函数
export const formatDateTime = (dateTime, format = 'YYYY-MM-DD HH:mm:ss') => {
    if (!dateTime) return ''
    return dayjs(dateTime).format(format)
}

// 简短日期格式
export const formatShortDate = (dateTime) => {
    if (!dateTime) return ''
    return dayjs(dateTime).format('MM-DD HH:mm')
}

// 仅日期
export const formatDateOnly = (dateTime) => {
    if (!dateTime) return ''
    return dayjs(dateTime).format('YYYY-MM-DD')
}

// 仅时间
export const formatTimeOnly = (dateTime) => {
    if (!dateTime) return ''
    return dayjs(dateTime).format('HH:mm:ss')
}

// 相对时间（3天前，2小时后等）
export const formatRelativeTime = (dateTime) => {
    if (!dateTime) return ''
    return dayjs(dateTime).fromNow()
}

// 导出 dayjs 实例以便其他高级用法
export { dayjs }