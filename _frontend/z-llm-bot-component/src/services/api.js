/**
 * z-llm-bot API client。
 * z-llm-bot 是 CLI/TUI 形态的 agent 运行时（z-llm-bot-core 无 REST 层），
 * 这里不绑定任何后端端点；configureBot 预留 apiBase 以便后续接入管理面。
 */
import {createRequest} from '@yuku123/z-frontend-common'

const request = createRequest({baseURL: '', tokenKey: 'zllm_bot_token'})

export default request

export function configureBot(config) {
    if (config && config.apiBase !== undefined) {
        request.defaults.baseURL = config.apiBase
    }
}

export const botApi = {}
