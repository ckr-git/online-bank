import { useState, useEffect } from 'react'
import { Form, Select, InputNumber, Button, Card, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { depositApi } from '@/api/deposit'
import { accountApi } from '@/api/account'
import type { Account } from '@/types/account'
import type { DepositRequest } from '@/types/deposit'

const termOptions = [
  { value: 3, label: '3个月 (利率1.1%)' },
  { value: 6, label: '6个月 (利率1.3%)' },
  { value: 12, label: '1年 (利率1.5%)' },
  { value: 36, label: '3年 (利率2.0%)' },
]

export default function DepositNew() {
  const [loading, setLoading] = useState(false)
  const [accounts, setAccounts] = useState<Account[]>([])
  const navigate = useNavigate()
  const [form] = Form.useForm()

  useEffect(() => { fetchAccounts() }, [])

  const fetchAccounts = async () => {
    try {
      const res = await accountApi.list()
      if (res.code === 200) setAccounts(res.data || [])
    } catch {
      message.error('获取账户失败')
    }
  }

  const handleSubmit = async (values: DepositRequest) => {
    setLoading(true)
    try {
      const res = await depositApi.create(values)
      if (res.code === 200) {
        message.success('存款成功')
        navigate('/deposit')
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('存款失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="新建定期存款" style={{ maxWidth: 500, margin: '0 auto' }}>
        <Form form={form} onFinish={handleSubmit} layout="vertical">
          <Form.Item name="accountId" label="付款账户" rules={[{ required: true }]}>
            <Select placeholder="选择账户">
              {accounts.map((acc) => (
                <Select.Option key={acc.id} value={acc.id}>
                  {acc.accountNo} (余额: ¥{acc.balance.toFixed(2)})
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="amount" label="存款金额" rules={[{ required: true }]}>
            <InputNumber style={{ width: '100%' }} min={100} precision={2} placeholder="最低100元" />
          </Form.Item>
          <Form.Item name="term" label="存款期限" rules={[{ required: true }]}>
            <Select placeholder="选择期限" options={termOptions} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>确认存款</Button>
          </Form.Item>
        </Form>
      </Card>
  )
}
