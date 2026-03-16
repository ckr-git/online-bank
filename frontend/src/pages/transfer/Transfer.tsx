import { useState, useEffect } from 'react'
import { Form, Input, Button, Select, InputNumber, message, Card } from 'antd'
import { useNavigate } from 'react-router-dom'
import { transferApi } from '@/api/transfer'
import { accountApi } from '@/api/account'
import type { Account } from '@/types/account'
import type { Payee, TransferRequest } from '@/types/transfer'

export default function Transfer() {
  const [loading, setLoading] = useState(false)
  const [accounts, setAccounts] = useState<Account[]>([])
  const [payees, setPayees] = useState<Payee[]>([])
  const navigate = useNavigate()
  const [form] = Form.useForm()

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    try {
      const [accRes, payeeRes] = await Promise.all([
        accountApi.list(),
        transferApi.listPayees(),
      ])
      if (accRes.code === 200) setAccounts(accRes.data || [])
      if (payeeRes.code === 200) setPayees(payeeRes.data || [])
    } catch {
      message.error('获取数据失败')
    }
  }

  const handlePayeeSelect = (payeeId: number) => {
    const payee = payees.find((p) => p.id === payeeId)
    if (payee) {
      form.setFieldsValue({ toAccount: payee.payeeAccount })
    }
  }

  const handleSubmit = async (values: TransferRequest) => {
    setLoading(true)
    try {
      const res = await transferApi.transfer(values)
      if (res.code === 200) {
        message.success(`转账成功，交易号: ${res.data}`)
        navigate('/account')
      } else {
        message.error(res.message)
      }
    } catch (e: any) {
      message.error(e.message || '转账失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="转账汇款" style={{ maxWidth: 500, margin: '0 auto' }}>
        <Form form={form} onFinish={handleSubmit} layout="vertical">
          <Form.Item
            name="fromAccount"
            label="付款账户"
            rules={[{ required: true, message: '请选择付款账户' }]}
          >
            <Select placeholder="选择付款账户">
              {accounts.map((acc) => (
                <Select.Option key={acc.id} value={acc.accountNo}>
                  {acc.accountNo} (余额: ¥{acc.balance.toFixed(2)})
                </Select.Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item label="常用收款人">
            <Select placeholder="选择常用收款人" onChange={handlePayeeSelect} allowClear>
              {payees.map((p) => (
                <Select.Option key={p.id} value={p.id}>
                  {p.payeeName} - {p.payeeAccount}
                </Select.Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="toAccount"
            label="收款账号"
            rules={[{ required: true, message: '请输入收款账号' }]}
          >
            <Input placeholder="收款账号" />
          </Form.Item>

          <Form.Item
            name="amount"
            label="转账金额"
            rules={[{ required: true, message: '请输入金额' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0.01}
              max={50000}
              precision={2}
              placeholder="金额 (单笔限额5万)"
            />
          </Form.Item>

          <Form.Item name="remark" label="备注">
            <Input.TextArea placeholder="备注（选填）" rows={2} />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              确认转账
            </Button>
          </Form.Item>
        </Form>
      </Card>
  )
}
