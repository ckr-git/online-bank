import { useState, useEffect } from 'react'
import { Table, Button, Modal, Form, Input, message, Card, Popconfirm } from 'antd'
import { transferApi } from '@/api/transfer'
import type { Payee } from '@/types/transfer'

export default function PayeeList() {
  const [payees, setPayees] = useState<Payee[]>([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()

  useEffect(() => {
    fetchPayees()
  }, [])

  const fetchPayees = async () => {
    setLoading(true)
    try {
      const res = await transferApi.listPayees()
      if (res.code === 200) setPayees(res.data || [])
    } finally {
      setLoading(false)
    }
  }

  const handleAdd = async (values: any) => {
    try {
      const res = await transferApi.addPayee(values)
      if (res.code === 200) {
        message.success('添加成功')
        setModalOpen(false)
        form.resetFields()
        fetchPayees()
      }
    } catch {
      message.error('添加失败')
    }
  }

  const handleDelete = async (id: number) => {
    try {
      await transferApi.deletePayee(id)
      message.success('删除成功')
      fetchPayees()
    } catch {
      message.error('删除失败')
    }
  }

  const columns = [
    { title: '收款人', dataIndex: 'payeeName', key: 'payeeName' },
    { title: '账号', dataIndex: 'payeeAccount', key: 'payeeAccount' },
    { title: '开户行', dataIndex: 'bankName', key: 'bankName' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: Payee) => (
        <Popconfirm title="确定删除？" onConfirm={() => handleDelete(record.id)}>
          <Button type="link" danger>删除</Button>
        </Popconfirm>
      ),
    },
  ]

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Card
        title="收款人管理"
        extra={<Button type="primary" onClick={() => setModalOpen(true)}>添加收款人</Button>}
      >
        <Table dataSource={payees} columns={columns} rowKey="id" loading={loading} />
      </Card>

      <Modal title="添加收款人" open={modalOpen} onCancel={() => setModalOpen(false)} footer={null}>
        <Form form={form} onFinish={handleAdd} layout="vertical">
          <Form.Item name="payeeName" label="收款人姓名" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="payeeAccount" label="收款账号" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="bankName" label="开户行">
            <Input />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block>确定</Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
