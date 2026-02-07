import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message, Descriptions } from 'antd'
import { useParams, useNavigate } from 'react-router-dom'
import { loanApi } from '@/api/loan'
import type { Loan, RepaymentPlan } from '@/types/loan'

const planStatusColorMap: Record<number, string> = {
  1: 'warning',
  2: 'success',
  3: 'error',
}

export default function LoanRepay() {
  const { id } = useParams<{ id: string }>()
  const [loan, setLoan] = useState<Loan | null>(null)
  const [plans, setPlans] = useState<RepaymentPlan[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    if (id) {
      fetchLoan()
      fetchPlans()
    }
  }, [id])

  const fetchLoan = async () => {
    const res = await loanApi.detail(id!)
    if (res.code === 200) setLoan(res.data)
  }

  const fetchPlans = async () => {
    setLoading(true)
    try {
      const res = await loanApi.getRepaymentPlan(id!)
      if (res.code === 200) setPlans(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const handleRepay = async (planId: string | number) => {
    try {
      const res = await loanApi.repay(id!, planId)
      if (res.code === 200) {
        message.success('还款成功')
        fetchPlans()
        fetchLoan()
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('还款失败')
    }
  }

  const columns = [
    { title: '期数', dataIndex: 'period', key: 'period' },
    { title: '本金', dataIndex: 'principal', key: 'principal', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '利息', dataIndex: 'interest', key: 'interest', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '本期应还', dataIndex: 'totalAmount', key: 'totalAmount', render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '应还日期', dataIndex: 'dueDate', key: 'dueDate' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number, r: RepaymentPlan) => <Tag color={planStatusColorMap[v]}>{r.statusName}</Tag> },
    {
      title: '操作', key: 'action',
      render: (_: any, record: RepaymentPlan) => record.status === 1 && (
        <Button type="primary" size="small" onClick={() => handleRepay(record.id)}>还款</Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="还款计划" extra={<Button onClick={() => navigate('/loan')}>返回列表</Button>}>
        {loan && (
          <Descriptions bordered size="small" style={{ marginBottom: 24 }}>
            <Descriptions.Item label="贷款编号">{loan.loanNo}</Descriptions.Item>
            <Descriptions.Item label="产品类型">{loan.productTypeName}</Descriptions.Item>
            <Descriptions.Item label="贷款金额">¥{loan.amount.toFixed(2)}</Descriptions.Item>
            <Descriptions.Item label="年利率">{(loan.rate * 100).toFixed(2)}%</Descriptions.Item>
            <Descriptions.Item label="期限">{loan.term}个月</Descriptions.Item>
            <Descriptions.Item label="状态">{loan.statusName}</Descriptions.Item>
          </Descriptions>
        )}
        <Table dataSource={plans} columns={columns} rowKey="id" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
