import request from './index.js'

// 1. 提交对诗
export function submitBattlePoem(playerInput, keyword) {
    return request({
        url: '/battle/submit', // 👈 去掉了前面的 /api
        method: 'post',
        params: { playerInput, keyword }
    })
}

// 2. 游戏结束：保存真实战绩落库
export function saveBattleRecord(score, maxCombo) {
    return request({
        url: '/battle/saveRecord', // 👈 去掉了前面的 /api
        method: 'post',
        params: { score, maxCombo }
    })
}

// 3. 打开看板：获取数据库真实的统计数据
export function getBattleStats() {
    return request({
        url: '/battle/stats', // 👈 去掉了前面的 /api
        method: 'get'
    })
}