import request from './index'

/**
 * 提交诗句进行古风对决
 * @param {string} playerInput 玩家输入的诗句
 * @param {string} keyword 本轮飞花令的关键字
 * @returns {Promise} 返回包含 success 和 message 的结果
 */
export function submitBattlePoem(playerInput, keyword = '月') {
    return request({
        url: '/battle/submit',
        method: 'post',
        // 因为你在后端 Controller 中使用的是 @RequestParam，所以这里用 params 传参
        params: {
            playerInput,
            keyword
        }
    })
}