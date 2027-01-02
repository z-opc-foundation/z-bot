import { HomeOutlined, ReadOutlined, RobotOutlined } from '@ant-design/icons'
import Console from './pages/Console'


export {default as Console} from './pages/Console'
import HomePage from './pages/HomePage'
import ComponentDocPage from './pages/ComponentDoc.jsx'

/** 菜单 + 路由清单（lead 008 §10/§14/§16 批量落地）。App 壳在 suit 侧组装。 */
export const appMeta = { title: 'z-llm-bot Agent 运行时', short: 'z-llm-bot' }

export const menuItems = [
    { key: '/z-llm-bot/home', label: '首页', icon: <HomeOutlined /> },
    { key: '/z-llm-bot/console', label: '能力地图', icon: <RobotOutlined /> },
    { key: '/z-llm-bot/docs', label: '组件文档', icon: <ReadOutlined /> },
]

export const routes = [
    { path: '/z-llm-bot/home', Component: HomePage },
    { path: '/z-llm-bot/console', Component: Console },
    { path: '/z-llm-bot/docs', Component: ComponentDocPage },
]

export { default as HomePage } from './pages/HomePage'
export { default as LoginPage } from './pages/LoginPage'
// 主壳接线用：文档页统一以 ComponentDocPage 这个名字从主入口导出。
export { default as ComponentDocPage } from './pages/ComponentDoc.jsx'
