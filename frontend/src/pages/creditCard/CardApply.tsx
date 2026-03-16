import { useState } from 'react'
import { Form, Select, Button, Card, message, Result } from 'antd'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { creditCardApi } from '@/api/creditCard'
import type { CreditCardApplyRequest } from '@/types/creditCard'
import WorkflowTimeline from '@/components/WorkflowTimeline'

const cardTypeOptions = [
  { value: 1, label: '普卡 (额度1万)' },
  { value: 2, label: '金卡 (额度5万)' },
  { value: 3, label: '白金卡 (额度20万)' },
]

export default function CardApply() {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const navigate = useNavigate()
  const { t } = useTranslation()

  const onFinish = async (values: CreditCardApplyRequest) => {
    setLoading(true)
    try {
      const res = await creditCardApi.apply(values)
      if (res.code === 200) {
        setSuccess(true)
      } else {
        message.error(res.message)
      }
    } catch {
      message.error('申请失败')
    } finally {
      setLoading(false)
    }
  }

  if (success) {
    return (
      <Card>
        <Result
          status="info"
          title={t('workflow.submitted')}
          extra={[
            <Button type="primary" key="list" onClick={() => navigate('/credit-card')}>
              查看我的信用卡
            </Button>,
          ]}
        />
        <div style={{ maxWidth: 400, margin: '0 auto' }}>
          <WorkflowTimeline
            steps={[
              t('workflow.timeline.submitted'),
              t('workflow.timeline.riskCheck'),
              t('workflow.timeline.managerReview'),
              t('workflow.timeline.result'),
            ]}
            currentStep={1}
          />
        </div>
      </Card>
    )
  }

  return (
    <Card title="申请信用卡" style={{ maxWidth: 500, margin: '0 auto' }}>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            name="cardType"
            label="卡片类型"
            rules={[{ required: true, message: '请选择卡片类型' }]}
          >
            <Select options={cardTypeOptions} placeholder="请选择卡片类型" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              提交申请
            </Button>
          </Form.Item>
        </Form>
      </Card>
  )
}
