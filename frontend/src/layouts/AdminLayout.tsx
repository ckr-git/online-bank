import { useState } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Layout, Menu, Button, Typography } from 'antd'
import {
  DashboardOutlined,
  AuditOutlined,
  FileSearchOutlined,
  LogoutOutlined,
  BarChartOutlined,
} from '@ant-design/icons'
import { useAdminStore } from '@/stores/adminStore'
import { useTranslation } from 'react-i18next'
import LanguageSwitcher from '@/components/LanguageSwitcher'
import ThemeToggle from '@/components/ThemeToggle'

const { Header, Sider, Content } = Layout

export default function AdminLayout() {
  const navigate = useNavigate()
  const location = useLocation()
  const realName = useAdminStore((s) => s.realName)
  const adminLogout = useAdminStore((s) => s.adminLogout)
  const { t } = useTranslation()
  const [collapsed, setCollapsed] = useState(false)

  const menuItems = [
    { key: '/admin/dashboard', icon: <DashboardOutlined />, label: t('menu.adminDashboard') },
    {
      key: 'workflow',
      icon: <AuditOutlined />,
      label: t('menu.approval'),
      children: [
        { key: '/admin/workflow/pending', label: t('menu.pendingApproval') },
        { key: '/admin/workflow/history', label: t('menu.processed') },
      ],
    },
    {
      key: 'reports',
      icon: <BarChartOutlined />,
      label: t('menu.reports'),
      children: [
        { key: '/admin/reports/transaction', label: t('menu.transactionAnalysis') },
        { key: '/admin/reports/overdue', label: t('menu.overdueReport') },
        { key: '/admin/reports/products', label: t('menu.productRanking') },
      ],
    },
    { key: '/admin/audit', icon: <FileSearchOutlined />, label: t('menu.auditLog') },
  ]

  const handleLogout = () => {
    adminLogout()
    navigate('/admin/login')
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <a href="#admin-content" style={{ position: 'absolute', left: -9999, top: 0, zIndex: 999 }}>
        Skip to content
      </a>
      <Sider
        width={240}
        theme="dark"
        collapsible
        collapsed={collapsed}
        onCollapse={setCollapsed}
        breakpoint="md"
        role="navigation"
        aria-label="Admin navigation"
      >
        <div style={{ height: 64, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <Typography.Title level={4} style={{ color: '#fff', margin: 0 }}>
            {collapsed ? 'ADM' : t('menu.admin')}
          </Typography.Title>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          defaultOpenKeys={['workflow', 'reports']}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header style={{ background: '#fff', padding: '0 24px', display: 'flex', justifyContent: 'flex-end', alignItems: 'center', gap: 12 }}>
          <LanguageSwitcher />
          <ThemeToggle />
          <Typography.Text>{realName || t('menu.admin')}</Typography.Text>
          <Button icon={<LogoutOutlined />} onClick={handleLogout} aria-label={t('common.logout')}>{t('common.logout')}</Button>
        </Header>
        <Content id="admin-content" style={{ margin: 24, padding: 24, background: '#fff', borderRadius: 8, minHeight: 360 }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}
