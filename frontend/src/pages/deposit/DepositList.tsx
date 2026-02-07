import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { depositApi } from '@/api/deposit'
import type { Deposit } from '@/types/deposit'

const termMap: Record<number, string> = { 3: '3个月', 6: '6个月', 12: '1年', 36: '3年' }
const statusMap: Record<number, { text: string; color: string }> = {
  1: { text: '持有中', color: 'green' },
  2: { text: '已到期', color: 'orange' },
  3: { text: '已支取', color: 'default' },
}

export default function DepositList() {
  const [deposits, setDeposits] = useState<Deposit[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => { fetchDeposits() }, [])

  const fetchDeposits = async () => {
    setLoading(true)
    try {
      const res = await depositApi.list()
      if (res.code === 200) setDeposits(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const handleWithdraw = async (id: number) => {
    try {
      const res = await depositApi.withdraw(id)
      if (res.code === 200) {
        message.success('支取成功')
        fetchDeposits()
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('支取失败')
    }
  }

  const columns = [
    { title: '账号', dataIndex: 'accountNo', key: 'accountNo' },
    { title: '金额', dataIndex: 'amount', key: 'amount', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '期限', dataIndex: 'term', key: 'term', render: (v: number) => termMap[v] || v },
    { title: '利率', dataIndex: 'rate', key: 'rate', render: (v: number) => `${(v * 100).toFixed(2)}%` },
    { title: '预期利息', dataIndex: 'expectedInterest', key: 'expectedInterest', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '到期日', dataIndex: 'endDate', key: 'endDate' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number) => <Tag color={statusMap[v]?.color}>{statusMap[v]?.text}</Tag> },
    {
      title: '操作', key: 'action',
      render: (_: any, record: Deposit) => record.status === 1 && (
        <Button type="link" onClick={() => handleWithdraw(record.id)}>支取</Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="定期存款" extra={<Button type="primary" onClick={() => navigate('/deposit/new')}>新建存款</Button>}>
        <Table dataSource={deposits} columns={columns} rowKey="id" loading={loading} />
      </Card>
    </div>
  )
}
