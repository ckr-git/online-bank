import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message, Popconfirm } from 'antd'
import { useNavigate } from 'react-router-dom'
import { financeApi } from '@/api/finance'
import type { FinanceHolding } from '@/types/finance'

const statusColorMap: Record<number, string> = {
  1: 'processing',
  2: 'default',
}

export default function HoldingList() {
  const [holdings, setHoldings] = useState<FinanceHolding[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => { fetchHoldings() }, [])

  const fetchHoldings = async () => {
    setLoading(true)
    try {
      const res = await financeApi.listHoldings()
      if (res.code === 200) setHoldings(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const handleRedeem = async (id: number) => {
    try {
      const res = await financeApi.redeem(id)
      if (res.code === 200) {
        message.success('赎回成功')
        fetchHoldings()
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('赎回失败')
    }
  }

  const columns = [
    { title: '产品名称', dataIndex: 'productName', key: 'productName' },
    { title: '风险等级', dataIndex: 'riskLevelName', key: 'riskLevelName' },
    { title: '持有金额', dataIndex: 'amount', key: 'amount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '当前市值', dataIndex: 'currentValue', key: 'currentValue',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '累计收益', dataIndex: 'profit', key: 'profit',
      render: (v: number) => (
        <span style={{ color: v >= 0 ? '#52c41a' : '#f5222d' }}>
          {v >= 0 ? '+' : ''}¥{v.toFixed(2)}
        </span>
      )},
    { title: '购买日期', dataIndex: 'buyDate', key: 'buyDate' },
    { title: '状态', dataIndex: 'status', key: 'status',
      render: (v: number, r: FinanceHolding) => (
        <Tag color={statusColorMap[v]}>{r.statusName}</Tag>
      )},
    {
      title: '操作', key: 'action',
      render: (_: any, record: FinanceHolding) => record.status === 1 && (
        <Popconfirm title="确定赎回?" onConfirm={() => handleRedeem(record.id)}>
          <Button type="link" danger>赎回</Button>
        </Popconfirm>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card
        title="我的持仓"
        extra={<Button type="primary" onClick={() => navigate('/finance')}>购买理财</Button>}
      >
        <Table dataSource={holdings} columns={columns} rowKey="id" loading={loading} />
      </Card>
    </div>
  )
}
