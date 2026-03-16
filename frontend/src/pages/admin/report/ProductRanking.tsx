import { useEffect, useState } from 'react'
import { Card, Spin, Empty, Table, message } from 'antd'
import ReactECharts from 'echarts-for-react'
import { adminApi, ProductRankItem } from '@/api/admin'

export default function ProductRanking() {
  const [ranking, setRanking] = useState<ProductRankItem[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true)
        const res = await adminApi.getProductRanking()
        setRanking(res.data || [])
      } catch (error) {
        console.error('Failed to fetch product ranking', error)
        message.error('获取产品排行数据失败')
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  const barOption = {
    tooltip: { trigger: 'axis' as const, axisPointer: { type: 'shadow' as const } },
    legend: { data: ['总投资金额'] },
    xAxis: { type: 'value' as const },
    yAxis: { type: 'category' as const, data: ranking.map(i => i.productName).reverse() },
    series: [
      {
        name: '总投资金额',
        type: 'bar' as const,
        data: ranking.map(i => i.totalAmount).reverse(),
        itemStyle: { color: '#1890ff' }
      }
    ]
  }

  const columns = [
    { title: '排名', key: 'rank', render: (_text: unknown, _record: ProductRankItem, index: number) => index + 1, width: 80 },
    { title: '产品名称', dataIndex: 'productName', key: 'productName' },
    { title: '总投资金额', dataIndex: 'totalAmount', key: 'totalAmount', render: (val: number) => `¥${val?.toLocaleString() ?? 0}` },
    { title: '持有用户数', dataIndex: 'holderCount', key: 'holderCount' },
  ]

  return (
    <Spin spinning={loading}>
      <Card title="理财产品金额排行 (Top 10)" style={{ marginBottom: 16 }}>
        {ranking.length > 0 ? <ReactECharts option={barOption} style={{ height: 400 }} /> : <Empty />}
      </Card>
      <Card title="产品详细数据">
        <Table
          dataSource={ranking}
          columns={columns}
          rowKey="productName"
          pagination={false}
          size="middle"
          locale={{ emptyText: <Empty /> }}
        />
      </Card>
    </Spin>
  )
}
