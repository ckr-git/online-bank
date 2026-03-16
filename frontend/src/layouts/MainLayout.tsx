import { useState } from 'react'
import { Layout, Menu } from 'antd'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import {
  HomeOutlined,
  SwapOutlined,
  TeamOutlined,
  LogoutOutlined,
  BankOutlined,
  MoneyCollectOutlined,
  FundOutlined,
  CreditCardOutlined,
} from '@ant-design/icons'
import { useUserStore } from '@/stores/userStore'
import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '@/components/LanguageSwitcher'
import ThemeToggle from '@/components/ThemeToggle'
import NotificationBell from '@/components/NotificationBell'

const { Sider, Header, Content } = Layout

export default function MainLayout() {
  const navigate = useNavigate()
  const location = useLocation()
  const logout = useUserStore((s) => s.logout)
  const { t } = useTranslation()
  const [collapsed, setCollapsed] = useState(false)

  const menuItems = [
    { key: '/account', icon: <HomeOutlined />, label: t('menu.account') },
    { key: '/transfer', icon: <SwapOutlined />, label: t('menu.transfer') },
    { key: '/payees', icon: <TeamOutlined />, label: t('menu.payees') },
    { key: '/deposit', icon: <BankOutlined />, label: t('menu.deposit') },
    { key: '/loan', icon: <MoneyCollectOutlined />, label: t('menu.loan') },
    { key: '/finance', icon: <FundOutlined />, label: t('menu.finance') },
    { key: '/credit-card', icon: <CreditCardOutlined />, label: t('menu.creditCard') },
  ]

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <a href="#main-content" style={{ position: 'absolute', left: -9999, top: 0, zIndex: 999 }}>
        Skip to content
      </a>
      <Sider
        width={220}
        theme="light"
        collapsible
        collapsed={collapsed}
        onCollapse={setCollapsed}
        breakpoint="md"
        role="navigation"
        aria-label="Main navigation"
      >
        <div style={styles.logo}>{collapsed ? 'OB' : t('common.onlineBank')}</div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header style={styles.header}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <NotificationBell />
            <LanguageSwitcher />
            <ThemeToggle />
            <span
              style={{ cursor: 'pointer' }}
              onClick={handleLogout}
              onKeyDown={(e) => { if (e.key === 'Enter' || e.key === ' ') handleLogout() }}
              role="button"
              tabIndex={0}
              aria-label={t('common.logout')}
            >
              <LogoutOutlined /> {t('common.logout')}
            </span>
          </div>
        </Header>
        <Content id="main-content" style={styles.content}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}

const styles: Record<string, React.CSSProperties> = {
  logo: {
    height: 64,
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontSize: 18,
    fontWeight: 600,
    color: '#1890ff',
  },
  header: {
    background: '#fff',
    padding: '0 24px',
    display: 'flex',
    justifyContent: 'flex-end',
    alignItems: 'center',
  },
  content: {
    padding: 24,
    background: '#f0f2f5',
    minHeight: '100vh',
  },
}
