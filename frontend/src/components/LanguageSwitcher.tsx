import { useTranslation } from 'react-i18next'
import { Segmented } from 'antd'

export default function LanguageSwitcher() {
  const { i18n } = useTranslation()

  const handleChange = (value: string | number) => {
    const lang = String(value)
    i18n.changeLanguage(lang)
    localStorage.setItem('language', lang)
  }

  return (
    <Segmented
      size="small"
      value={i18n.language}
      options={[
        { label: '中文', value: 'zh-CN' },
        { label: 'EN', value: 'en-US' },
      ]}
      onChange={handleChange}
    />
  )
}
