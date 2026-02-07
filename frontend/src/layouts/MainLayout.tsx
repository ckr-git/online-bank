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

const { Sider, Header, Content } = Layout

const menuItems = [
  { key: '/account', icon: <HomeOutlined />, label: '账户总览' },
  { key: '/transfer', icon: <SwapOutlined />, label: '转账汇款' },
  { key: '/payees', icon: <TeamOutlined />, label: '收款人管理' },
  { key: '/deposit', icon: <BankOutlined />, label: '定期存款' },
  { key: '/loan', icon: <MoneyCollectOutlined />, label: '贷款服务' },
  { key: '/finance', icon: <FundOutlined />, label: '理财产品' },
  { key: '/credit-card', icon: <CreditCardOutlined />, label: '信用卡' },
]

export default function MainLayout() {
  const navigate = useNavigate()
  const location = useLocation()
  const logout = useUserStore((s) => s.logout)

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider width={220} theme="light">
        <div style={styles.logo}>在线银行</div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header style={styles.header}>
          <span style={{ cursor: 'pointer' }} onClick={handleLogout}>
            <LogoutOutlined /> 退出
          </span>
        </Header>
        <Content style={styles.content}>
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
    background: '#f0f2f5',
  },
}
