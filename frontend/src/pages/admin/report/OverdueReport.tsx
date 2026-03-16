import { useEffect, useState } from 'react'
import { Card, Col, Row, Statistic, Spin, Empty, message } from 'antd'
import { WarningOutlined, PercentageOutlined, DollarOutlined } from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { adminApi, OverdueStats } from '@/api/admin'

export default function OverdueReport() {
  const [stats, setStats] = useState<OverdueStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true)
        const res = await adminApi.getOverdueStats()
        setStats(res.data)
      } catch (error) {
        console.error('Failed to fetch overdue stats', error)
        message.error('获取逾期报告数据失败')
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  const pieOption = {
    tooltip: { trigger: 'item' as const },
    legend: { orient: 'vertical' as const, left: 'left' },
    series: [
      {
        name: '逾期分布',
        type: 'pie' as const,
        radius: '50%',
        data: [
          { value: stats?.totalOverdue || 0, name: '逾期贷款', itemStyle: { color: '#cf1322' } },
          { value: Math.max(100 - (stats?.totalOverdue || 0), 0), name: '正常贷款', itemStyle: { color: '#52c41a' } }
        ],
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }
    ]
  }

  return (
    <Spin spinning={loading}>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="总逾期笔数" value={stats?.totalOverdue || 0} prefix={<WarningOutlined />} valueStyle={{ color: '#cf1322' }} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="逾期总金额" value={stats?.overdueAmount || 0} prefix={<DollarOutlined />} valueStyle={{ color: '#cf1322' }} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="逾期率" value={stats?.overdueRate || 0} precision={2} suffix="%" prefix={<PercentageOutlined />} valueStyle={{ color: '#cf1322' }} />
          </Card>
        </Col>
      </Row>
      <Card title="逾期状态分布" style={{ marginTop: 16 }}>
        {stats ? <ReactECharts option={pieOption} style={{ height: 400 }} /> : <Empty />}
      </Card>
    </Spin>
  )
}
