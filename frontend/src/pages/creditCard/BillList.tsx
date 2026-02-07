import { useState, useEffect } from 'react'
import { Table, Button, Card, Tag, message, Modal, InputNumber, Form } from 'antd'
import { useParams, useNavigate } from 'react-router-dom'
import { creditCardApi } from '@/api/creditCard'
import type { CreditBill } from '@/types/creditCard'

const statusColorMap: Record<number, string> = {
  1: 'default',
  2: 'warning',
  3: 'success',
  4: 'error',
}

export default function BillList() {
  const { id } = useParams<{ id: string }>()
  const [bills, setBills] = useState<CreditBill[]>([])
  const [loading, setLoading] = useState(false)
  const [repayModal, setRepayModal] = useState(false)
  const [currentBill, setCurrentBill] = useState<CreditBill | null>(null)
  const [form] = Form.useForm()
  const navigate = useNavigate()

  useEffect(() => { if (id) fetchBills() }, [id])

  const fetchBills = async () => {
    setLoading(true)
    try {
      const res = await creditCardApi.getBills(id!)
      if (res.code === 200) setBills(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const openRepay = (bill: CreditBill) => {
    setCurrentBill(bill)
    form.setFieldsValue({ amount: bill.unpaidAmount })
    setRepayModal(true)
  }

  const handleRepay = async () => {
    const values = await form.validateFields()
    try {
      const res = await creditCardApi.repay({
        billId: currentBill!.id,
        amount: values.amount,
      })
      if (res.code === 200) {
        message.success('还款成功')
        setRepayModal(false)
        fetchBills()
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('还款失败')
    }
  }

  const columns = [
    { title: '账单月份', dataIndex: 'billMonth', key: 'billMonth' },
    { title: '账单金额', dataIndex: 'billAmount', key: 'billAmount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '最低还款', dataIndex: 'minPayment', key: 'minPayment',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '已还金额', dataIndex: 'paidAmount', key: 'paidAmount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '待还金额', dataIndex: 'unpaidAmount', key: 'unpaidAmount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '还款截止日', dataIndex: 'dueDate', key: 'dueDate' },
    { title: '状态', dataIndex: 'status', key: 'status',
      render: (v: number, r: CreditBill) => <Tag color={statusColorMap[v]}>{r.statusName}</Tag> },
    {
      title: '操作', key: 'action',
      render: (_: any, record: CreditBill) => record.status === 2 && (
        <Button type="primary" size="small" onClick={() => openRepay(record)}>还款</Button>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="账单明细" extra={<Button onClick={() => navigate('/credit-card')}>返回</Button>}>
        <Table dataSource={bills} columns={columns} rowKey="id" loading={loading} />
      </Card>

      <Modal title="还款" open={repayModal} onOk={handleRepay} onCancel={() => setRepayModal(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="amount" label="还款金额" rules={[{ required: true }]}>
            <InputNumber min={0.01} max={currentBill?.unpaidAmount} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
