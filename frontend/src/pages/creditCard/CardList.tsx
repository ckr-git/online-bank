import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { creditCardApi } from '@/api/creditCard'
import type { CreditCard } from '@/types/creditCard'

const statusColorMap: Record<number, string> = {
  1: 'processing',
  2: 'success',
  3: 'warning',
  4: 'default',
}

export default function CardList() {
  const [cards, setCards] = useState<CreditCard[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => { fetchCards() }, [])

  const fetchCards = async () => {
    setLoading(true)
    try {
      const res = await creditCardApi.list()
      if (res.code === 200) setCards(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '卡号', dataIndex: 'cardNo', key: 'cardNo',
      render: (v: string) => v.replace(/(\d{4})(?=\d)/g, '$1 ') },
    { title: '卡片类型', dataIndex: 'cardTypeName', key: 'cardTypeName' },
    { title: '信用额度', dataIndex: 'creditLimit', key: 'creditLimit',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '可用额度', dataIndex: 'availableLimit', key: 'availableLimit',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '账单日', dataIndex: 'billDay', key: 'billDay',
      render: (v: number) => `每月${v}日` },
    { title: '还款日', dataIndex: 'dueDay', key: 'dueDay',
      render: (v: number) => `每月${v}日` },
    { title: '状态', dataIndex: 'status', key: 'status',
      render: (v: number, r: CreditCard) => <Tag color={statusColorMap[v]}>{r.statusName}</Tag> },
    {
      title: '操作', key: 'action',
      render: (_: any, record: CreditCard) => record.status === 2 && (
        <Button type="link" onClick={() => navigate(`/credit-card/${record.id}/bills`)}>
          查看账单
        </Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="我的信用卡" extra={
        <Button type="primary" onClick={() => navigate('/credit-card/apply')}>申请信用卡</Button>
      }>
        <Table dataSource={cards} columns={columns} rowKey="id" loading={loading} />
      </Card>
    </div>
  )
}
