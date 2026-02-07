import { useState, useEffect } from 'react'
import { Form, InputNumber, Button, Card, message, Result, Descriptions, Tag, Select } from 'antd'
import { useParams, useNavigate } from 'react-router-dom'
import { financeApi } from '@/api/finance'
import { accountApi } from '@/api/account'
import type { FinanceProduct, FinanceBuyRequest } from '@/types/finance'
import type { Account } from '@/types/account'

const riskColorMap: Record<number, string> = {
  1: 'green', 2: 'blue', 3: 'orange', 4: 'red',
}

export default function FinanceBuy() {
  const { id } = useParams<{ id: string }>()
  const [form] = Form.useForm()
  const [product, setProduct] = useState<FinanceProduct | null>(null)
  const [accounts, setAccounts] = useState<Account[]>([])
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    if (id) fetchProduct()
    fetchAccounts()
  }, [id])

  const fetchProduct = async () => {
    const res = await financeApi.getProduct(id!)
    if (res.code === 200) setProduct(res.data)
  }

  const fetchAccounts = async () => {
    const res = await accountApi.list()
    if (res.code === 200) setAccounts(res.data || [])
  }

  const onFinish = async (values: { accountId: string | number; amount: number }) => {
    setLoading(true)
    try {
      const req: FinanceBuyRequest = { accountId: values.accountId, productId: id!, amount: values.amount }
      const res = await financeApi.buy(req)
      if (res.code === 200) {
        setSuccess(true)
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('购买失败')
    } finally {
      setLoading(false)
    }
  }

  if (success) {
    return (
      <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
        <Card>
          <Result
            status="success"
            title="购买成功"
            subTitle="您的理财产品已购买成功"
            extra={[
              <Button type="primary" key="holdings" onClick={() => navigate('/finance/holdings')}>
                查看我的持仓
              </Button>,
            ]}
          />
        </Card>
      </div>
    )
  }

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="购买理财产品" style={{ maxWidth: 600, margin: '0 auto' }}>
        {product && (
          <Descriptions bordered size="small" style={{ marginBottom: 24 }}>
            <Descriptions.Item label="产品名称">{product.productName}</Descriptions.Item>
            <Descriptions.Item label="风险等级">
              <Tag color={riskColorMap[product.riskLevel]}>{product.riskLevelName}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="产品类型">{product.productTypeName}</Descriptions.Item>
            <Descriptions.Item label="起购金额">¥{product.minAmount.toFixed(2)}</Descriptions.Item>
            <Descriptions.Item label="预期收益">
              {(product.expectedRateMin * 100).toFixed(2)}%-{(product.expectedRateMax * 100).toFixed(2)}%
            </Descriptions.Item>
            <Descriptions.Item label="期限">{product.term ? `${product.term}天` : '活期'}</Descriptions.Item>
          </Descriptions>
        )}
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item name="accountId" label="付款账户" rules={[{ required: true, message: '请选择付款账户' }]}>
            <Select placeholder="选择账户">
              {accounts.map((acc) => (
                <Select.Option key={acc.id} value={acc.id}>
                  {acc.accountNo} (余额: ¥{acc.balance.toFixed(2)})
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="amount"
            label="购买金额(元)"
            rules={[{ required: true, message: '请输入购买金额' }]}
          >
            <InputNumber
              min={product?.minAmount || 1000}
              style={{ width: '100%' }}
              placeholder={`最低${product?.minAmount || 1000}元`}
            />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              确认购买
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}
