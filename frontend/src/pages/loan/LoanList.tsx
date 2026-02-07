import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { loanApi } from '@/api/loan'
import type { Loan } from '@/types/loan'

const statusColorMap: Record<number, string> = {
  1: 'processing',
  2: 'success',
  3: 'default',
  4: 'error',
}

export default function LoanList() {
  const [loans, setLoans] = useState<Loan[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => { fetchLoans() }, [])

  const fetchLoans = async () => {
    setLoading(true)
    try {
      const res = await loanApi.list()
      if (res.code === 200) setLoans(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '贷款编号', dataIndex: 'loanNo', key: 'loanNo' },
    { title: '产品类型', dataIndex: 'productTypeName', key: 'productTypeName' },
    { title: '贷款金额', dataIndex: 'amount', key: 'amount', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '年利率', dataIndex: 'rate', key: 'rate', render: (v: number) => `${(v * 100).toFixed(2)}%` },
    { title: '期限(月)', dataIndex: 'term', key: 'term' },
    { title: '月供', dataIndex: 'monthlyPayment', key: 'monthlyPayment', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number, r: Loan) => <Tag color={statusColorMap[v]}>{r.statusName}</Tag> },
    {
      title: '操作', key: 'action',
      render: (_: any, record: Loan) => record.status === 2 && (
        <Button type="link" onClick={() => navigate(`/loan/${record.id}/repay`)}>还款</Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="我的贷款" extra={<Button type="primary" onClick={() => navigate('/loan/apply')}>申请贷款</Button>}>
        <Table dataSource={loans} columns={columns} rowKey="id" loading={loading} />
      </Card>
    </div>
  )
}
