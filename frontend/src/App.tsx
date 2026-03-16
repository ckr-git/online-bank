import { RouterProvider } from 'react-router-dom'
import { ConfigProvider, theme } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import enUS from 'antd/locale/en_US'
import { router } from '@/router'
import { useThemeStore } from '@/stores/themeStore'
import { useTranslation } from 'react-i18next'

export default function App() {
  const isDark = useThemeStore((s) => s.isDark)
  const { i18n } = useTranslation()

  const antdLocale = i18n.language === 'en-US' ? enUS : zhCN

  return (
    <ConfigProvider
      locale={antdLocale}
      theme={{
        algorithm: isDark ? theme.darkAlgorithm : theme.defaultAlgorithm,
        token: { colorPrimary: '#1890ff' },
      }}
    >
      <RouterProvider router={router} future={{ v7_startTransition: true }} />
    </ConfigProvider>
  )
}
