import { useEffect, useState } from 'react'
import { Card, Col, Row, Statistic, Spin, Empty, message } from 'antd'
import { ClockCircleOutlined, SwapOutlined, UserAddOutlined, WarningOutlined } from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { adminApi, DashboardStats, TrendPoint } from '@/api/admin'

export default function AdminDashboard() {
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [txTrend, setTxTrend] = useState<TrendPoint[]>([])
  const [accountGrowth, setAccountGrowth] = useState<TrendPoint[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true)
        const [statsRes, txRes, accountRes] = await Promise.all([
          adminApi.getDashboardStats(),
          adminApi.getTransactionTrend(30),
          adminApi.getAccountGrowth(30),
        ])
        setStats(statsRes.data)
        setTxTrend(txRes.data || [])
        setAccountGrowth(accountRes.data || [])
      } catch (error) {
        console.error('Failed to fetch dashboard data', error)
        message.error('获取仪表盘数据失败')
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  const txOption = {
    tooltip: { trigger: 'axis' as const },
    legend: { data: ['交易笔数', '交易金额'] },
    xAxis: { type: 'category' as const, data: txTrend.map(i => i.date) },
    yAxis: [
      { type: 'value' as const, name: '笔数' },
      { type: 'value' as const, name: '金额', alignTicks: true, axisLine: { show: true } }
    ],
    series: [
      { name: '交易笔数', type: 'line' as const, data: txTrend.map(i => i.count), yAxisIndex: 0, itemStyle: { color: '#1890ff' } },
      { name: '交易金额', type: 'line' as const, data: txTrend.map(i => i.totalAmount), yAxisIndex: 1, itemStyle: { color: '#52c41a' } }
    ]
  }

  const accountOption = {
    tooltip: { trigger: 'axis' as const },
    xAxis: { type: 'category' as const, data: accountGrowth.map(i => i.date) },
    yAxis: { type: 'value' as const },
    series: [
      { name: '新开户', type: 'bar' as const, data: accountGrowth.map(i => i.newAccounts), itemStyle: { color: '#1890ff' } }
    ]
  }

  return (
    <Spin spinning={loading}>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="待审批" value={stats?.pendingApprovals || 0} prefix={<ClockCircleOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="今日交易量" value={stats?.todayTxCount || 0} prefix={<SwapOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="新开户" value={stats?.todayNewAccounts || 0} prefix={<UserAddOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic title="逾期笔数" value={stats?.overdueCount || 0} prefix={<WarningOutlined />} valueStyle={{ color: '#cf1322' }} />
          </Card>
        </Col>
      </Row>
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} lg={12}>
          <Card title="近30天交易趋势">
            {txTrend.length > 0 ? <ReactECharts option={txOption} style={{ height: 350 }} /> : <Empty />}
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="近30天开户趋势">
            {accountGrowth.length > 0 ? <ReactECharts option={accountOption} style={{ height: 350 }} /> : <Empty />}
          </Card>
        </Col>
      </Row>
    </Spin>
  )
}
