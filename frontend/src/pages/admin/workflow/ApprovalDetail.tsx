import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Descriptions, Timeline, Button, Space, Modal, Input, Tag, message, Spin } from 'antd'
import { CheckOutlined, CloseOutlined, RollbackOutlined } from '@ant-design/icons'
import { adminApi, type WorkflowInstanceVO } from '@/api/admin'

const stateColorMap: Record<string, string> = {
  APPROVED: 'success',
  REJECTED: 'error',
  CANCELLED: 'default',
  RISK_REVIEW: 'processing',
  MANAGER_REVIEW: 'warning',
  CREDIT_CHECK: 'processing',
}

const actionColorMap: Record<string, string> = {
  APPROVE: 'green',
  REJECT: 'red',
  RETURN: 'orange',
  CANCEL: 'default',
}

export default function ApprovalDetail() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [detail, setDetail] = useState<WorkflowInstanceVO | null>(null)
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  const [commentModal, setCommentModal] = useState<{ visible: boolean; action: string }>({ visible: false, action: '' })
  const [comment, setComment] = useState('')

  const fetchDetail = async () => {
    if (!id) return
    setLoading(true)
    try {
      const res = await adminApi.getInstanceDetail(Number(id))
      if (res.code === 200) setDetail(res.data)
    } catch {
      message.error('获取详情失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchDetail() }, [id])

  const handleAction = async (action: string) => {
    if (!detail?.currentTask) return
    if (action === 'REJECT' || action === 'RETURN') {
      setCommentModal({ visible: true, action })
      return
    }
    await executeAction(action, '')
  }

  const executeAction = async (action: string, actionComment: string) => {
    if (!detail?.currentTask) return
    setActionLoading(true)
    try {
      const taskId = detail.currentTask.taskId
      if (action === 'APPROVE') await adminApi.approveTask(taskId, actionComment)
      else if (action === 'REJECT') await adminApi.rejectTask(taskId, actionComment)
      else if (action === 'RETURN') await adminApi.returnTask(taskId, actionComment)
      message.success('操作成功')
      setCommentModal({ visible: false, action: '' })
      setComment('')
      fetchDetail()
    } catch {
      message.error('操作失败')
    } finally {
      setActionLoading(false)
    }
  }

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />
  if (!detail) return <div>流程实例不存在</div>

  const inst = detail.instance

  return (
    <div>
      <Button onClick={() => navigate(-1)} style={{ marginBottom: 16 }}>返回</Button>

      <Card title="流程信息" style={{ marginBottom: 16 }}>
        <Descriptions column={2}>
          <Descriptions.Item label="流程名称">{detail.definitionName}</Descriptions.Item>
          <Descriptions.Item label="业务类型">{inst.bizType}</Descriptions.Item>
          <Descriptions.Item label="业务编号">{inst.bizId}</Descriptions.Item>
          <Descriptions.Item label="当前状态">
            <Tag color={stateColorMap[inst.currentState] || 'default'}>{inst.currentState}</Tag>
          </Descriptions.Item>
          <Descriptions.Item label="发起人ID">{inst.initiatorId}</Descriptions.Item>
          <Descriptions.Item label="创建时间">{inst.createdAt}</Descriptions.Item>
        </Descriptions>
      </Card>

      {detail.currentTask && inst.status === 1 && (
        <Card title="审批操作" style={{ marginBottom: 16 }}>
          <Space>
            <Button type="primary" icon={<CheckOutlined />} loading={actionLoading} onClick={() => handleAction('APPROVE')}>
              通过
            </Button>
            <Button danger icon={<CloseOutlined />} loading={actionLoading} onClick={() => handleAction('REJECT')}>
              拒绝
            </Button>
            <Button icon={<RollbackOutlined />} loading={actionLoading} onClick={() => handleAction('RETURN')}>
              退回
            </Button>
          </Space>
        </Card>
      )}

      <Card title="审批历史">
        <Timeline
          items={detail.actions.map((action) => ({
            color: actionColorMap[action.actionType] || 'gray',
            children: (
              <div>
                <strong>{action.actionType}</strong> - 操作人: {action.operatorId}
                {action.comment && <div style={{ color: '#666' }}>{action.comment}</div>}
                <div style={{ color: '#999', fontSize: 12 }}>{action.createdAt}</div>
              </div>
            ),
          }))}
        />
        {detail.actions.length === 0 && <div style={{ color: '#999' }}>暂无审批记录</div>}
      </Card>

      <Modal
        title={commentModal.action === 'REJECT' ? '拒绝原因' : '退回说明'}
        open={commentModal.visible}
        onOk={() => executeAction(commentModal.action, comment)}
        onCancel={() => { setCommentModal({ visible: false, action: '' }); setComment('') }}
        confirmLoading={actionLoading}
      >
        <Input.TextArea
          rows={4}
          value={comment}
          onChange={(e) => setComment(e.target.value)}
          placeholder={commentModal.action === 'REJECT' ? '请输入拒绝原因（必填）' : '请输入退回说明'}
        />
      </Modal>
    </div>
  )
}
