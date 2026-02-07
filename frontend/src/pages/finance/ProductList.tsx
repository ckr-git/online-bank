import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { financeApi } from '@/api/finance'
import type { FinanceProduct } from '@/types/finance'

const riskColorMap: Record<number, string> = {
  1: 'green',
  2: 'blue',
  3: 'orange',
  4: 'red',
}

export default function ProductList() {
  const [products, setProducts] = useState<FinanceProduct[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => { fetchProducts() }, [])

  const fetchProducts = async () => {
    setLoading(true)
    try {
      const res = await financeApi.listProducts()
      if (res.code === 200) setProducts(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '产品代码', dataIndex: 'productCode', key: 'productCode' },
    { title: '产品名称', dataIndex: 'productName', key: 'productName' },
    { title: '风险等级', dataIndex: 'riskLevel', key: 'riskLevel',
      render: (v: number, r: FinanceProduct) => <Tag color={riskColorMap[v]}>{r.riskLevelName}</Tag> },
    { title: '产品类型', dataIndex: 'productTypeName', key: 'productTypeName' },
    { title: '起购金额', dataIndex: 'minAmount', key: 'minAmount', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '预期收益', key: 'rate',
      render: (_: any, r: FinanceProduct) => `${(r.expectedRateMin * 100).toFixed(2)}%-${(r.expectedRateMax * 100).toFixed(2)}%` },
    { title: '期限', dataIndex: 'term', key: 'term', render: (v: number | null) => v ? `${v}天` : '活期' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: FinanceProduct) => (
        <Button type="primary" size="small" onClick={() => navigate(`/finance/buy/${record.id}`)}>购买</Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="理财产品" extra={<Button onClick={() => navigate('/finance/holdings')}>我的持仓</Button>}>
        <Table dataSource={products} columns={columns} rowKey="id" loading={loading} />
      </Card>
    </div>
  )
}
