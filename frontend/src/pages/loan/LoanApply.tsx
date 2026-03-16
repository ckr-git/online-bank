import { useState } from 'react'
import { Form, InputNumber, Select, Button, Card, message, Result } from 'antd'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { loanApi } from '@/api/loan'
import type { LoanApplyRequest } from '@/types/loan'
import WorkflowTimeline from '@/components/WorkflowTimeline'

const productOptions = [
  { value: 1, label: '信用贷 (1-30万, 1-36月, 4.5%-18%)' },
  { value: 2, label: '房贷 (10-500万, 1-30年, 3.5%-5%)' },
  { value: 3, label: '车贷 (5-100万, 1-5年, 4%-8%)' },
]

const repaymentOptions = [
  { value: 1, label: '等额本息' },
  { value: 2, label: '等额本金' },
  { value: 3, label: '先息后本' },
]

export default function LoanApply() {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const navigate = useNavigate()
  const { t } = useTranslation()

  const onFinish = async (values: LoanApplyRequest) => {
    setLoading(true)
    try {
      const res = await loanApi.apply(values)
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
            <Button type="primary" key="list" onClick={() => navigate('/loan')}>
              查看我的贷款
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
    <Card title="申请贷款" style={{ maxWidth: 600, margin: '0 auto' }}>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item name="productType" label="贷款产品" rules={[{ required: true, message: '请选择贷款产品' }]}>
            <Select options={productOptions} placeholder="请选择贷款产品" />
          </Form.Item>
          <Form.Item name="amount" label="贷款金额(元)" rules={[{ required: true, message: '请输入贷款金额' }]}>
            <InputNumber min={10000} style={{ width: '100%' }} placeholder="最低10000元" />
          </Form.Item>
          <Form.Item name="term" label="贷款期限(月)" rules={[{ required: true, message: '请输入贷款期限' }]}>
            <InputNumber min={1} max={360} style={{ width: '100%' }} placeholder="1-360个月" />
          </Form.Item>
          <Form.Item name="repaymentMethod" label="还款方式" rules={[{ required: true, message: '请选择还款方式' }]}>
            <Select options={repaymentOptions} placeholder="请选择还款方式" />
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
