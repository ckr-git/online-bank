import { useEffect, useState } from 'react'
import { Card, Col, Row, Statistic, Spin, Empty, DatePicker, message } from 'antd'
import { SwapOutlined, DollarOutlined } from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { adminApi, TrendPoint } from '@/api/admin'
import dayjs from 'dayjs'

const { RangePicker } = DatePicker

export default function TransactionReport() {
  const [txTrend, setTxTrend] = useState<TrendPoint[]>([])
  const [loading, setLoading] = useState(true)
  const [days, setDays] = useState(30)

  const fetchData = async (fetchDays: number) => {
    try {
      setLoading(true)
      const txRes = await adminApi.getTransactionTrend(fetchDays)
      setTxTrend(txRes.data || [])
    } catch (error) {
      console.error('Failed to fetch transaction report', error)
      message.error('获取交易分析数据失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData(days)
  }, [days])

  const handleDateChange = (dates: [dayjs.Dayjs, dayjs.Dayjs] | null) => {
    if (dates && dates.length === 2) {
      const diff = dates[1].diff(dates[0], 'day')
      setDays(diff > 0 ? diff : 1)
    }
  }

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

  const totalCount = txTrend.reduce((sum, item) => sum + (item.count || 0), 0)
  const totalAmount = txTrend.reduce((sum, item) => sum + (item.totalAmount || 0), 0)

  return (
    <Spin spinning={loading}>
      <div style={{ marginBottom: 16 }}>
        <RangePicker
          onChange={handleDateChange as any}
          defaultValue={[dayjs().subtract(30, 'day'), dayjs()]}
        />
      </div>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12}>
          <Card>
            <Statistic title="总交易笔数" value={totalCount} prefix={<SwapOutlined />} />
          </Card>
        </Col>
        <Col xs={24} sm={12}>
          <Card>
            <Statistic title="总交易金额" value={totalAmount} prefix={<DollarOutlined />} />
          </Card>
        </Col>
      </Row>
      <Card title="交易趋势分析" style={{ marginTop: 16 }}>
        {txTrend.length > 0 ? <ReactECharts option={txOption} style={{ height: 400 }} /> : <Empty />}
      </Card>
    </Spin>
  )
}
