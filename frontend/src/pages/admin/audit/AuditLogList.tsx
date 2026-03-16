import { useEffect, useState } from 'react'
import { Table, Form, Input, Select, DatePicker, Button, Space, message } from 'antd'
import type { ColumnsType } from 'antd/es/table'
import { adminApi, type AuditEvent } from '@/api/admin'
import dayjs from 'dayjs'

export default function AuditLogList() {
  const [logs, setLogs] = useState<AuditEvent[]>([])
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(1)
  const [loading, setLoading] = useState(false)
  const [form] = Form.useForm()

  const fetchLogs = async (p: number, filters?: Record<string, unknown>) => {
    setLoading(true)
    try {
      const params: Record<string, unknown> = { page: p, size: 20, ...filters }
      const res = await adminApi.getAuditLogs(params)
      if (res.code === 200 && res.data) {
        setLogs(res.data.records)
        setTotal(res.data.total)
      }
    } catch {
      message.error('获取审计日志失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchLogs(page) }, [page])

  const onSearch = () => {
    const values = form.getFieldsValue()
    const filters: Record<string, unknown> = {}
    if (values.userId) filters.userId = values.userId
    if (values.action) filters.action = values.action
    if (values.resourceType) filters.resourceType = values.resourceType
    if (values.dateRange?.[0]) filters.startDate = values.dateRange[0].format('YYYY-MM-DDTHH:mm:ss')
    if (values.dateRange?.[1]) filters.endDate = values.dateRange[1].format('YYYY-MM-DDTHH:mm:ss')
    setPage(1)
    fetchLogs(1, filters)
  }

  const columns: ColumnsType<AuditEvent> = [
    { title: '用户ID', dataIndex: 'userId', width: 120 },
    { title: '用户类型', dataIndex: 'userType', width: 100 },
    { title: '操作', dataIndex: 'action', width: 180 },
    { title: '资源类型', dataIndex: 'resourceType', width: 120 },
    { title: '资源ID', dataIndex: 'resourceId', width: 160 },
    { title: 'IP', dataIndex: 'ip', width: 140 },
    { title: '时间', dataIndex: 'createdAt', width: 180 },
  ]

  return (
    <div>
      <Form form={form} layout="inline" style={{ marginBottom: 16, flexWrap: 'wrap', gap: 8 }}>
        <Form.Item name="userId">
          <Input placeholder="用户ID" style={{ width: 120 }} />
        </Form.Item>
        <Form.Item name="action">
          <Select placeholder="操作类型" allowClear style={{ width: 160 }}>
            <Select.Option value="USER_LOGIN">用户登录</Select.Option>
            <Select.Option value="TRANSFER_EXECUTE">转账</Select.Option>
            <Select.Option value="LOAN_APPLY">贷款申请</Select.Option>
            <Select.Option value="WORKFLOW_APPROVE">审批通过</Select.Option>
            <Select.Option value="WORKFLOW_REJECT">审批拒绝</Select.Option>
          </Select>
        </Form.Item>
        <Form.Item name="resourceType">
          <Input placeholder="资源类型" style={{ width: 120 }} />
        </Form.Item>
        <Form.Item name="dateRange">
          <DatePicker.RangePicker showTime />
        </Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" onClick={onSearch}>查询</Button>
            <Button onClick={() => { form.resetFields(); setPage(1); fetchLogs(1) }}>重置</Button>
          </Space>
        </Form.Item>
      </Form>

      <Table
        rowKey="id"
        columns={columns}
        dataSource={logs}
        loading={loading}
        pagination={{ current: page, total, pageSize: 20, onChange: setPage }}
        scroll={{ x: 1000 }}
      />
    </div>
  )
}
