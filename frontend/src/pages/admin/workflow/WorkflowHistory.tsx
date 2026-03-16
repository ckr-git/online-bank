import { useEffect, useState } from 'react'
import { Table, Tag, message } from 'antd'
import type { ColumnsType } from 'antd/es/table'
import { adminApi, type WorkflowTask } from '@/api/admin'

export default function WorkflowHistory() {
  const [tasks, setTasks] = useState<WorkflowTask[]>([])
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(1)
  const [loading, setLoading] = useState(false)

  const fetchTasks = async (p: number) => {
    setLoading(true)
    try {
      const res = await adminApi.getProcessedTasks(p, 20)
      if (res.code === 200 && res.data) {
        setTasks(res.data.records)
        setTotal(res.data.total)
      }
    } catch {
      message.error('获取已处理列表失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchTasks(page) }, [page])

  const statusMap: Record<number, { text: string; color: string }> = {
    1: { text: '已通过', color: 'success' },
    2: { text: '已拒绝', color: 'error' },
    3: { text: '已取消', color: 'default' },
  }

  const columns: ColumnsType<WorkflowTask> = [
    { title: '流程', dataIndex: 'definitionName', width: 160 },
    { title: '业务类型', dataIndex: 'bizType', width: 120 },
    { title: '业务编号', dataIndex: 'bizId', width: 180 },
    { title: '节点', dataIndex: 'taskName', width: 140 },
    {
      title: '结果', dataIndex: 'taskStatus', width: 100,
      render: (s: number) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag>,
    },
    { title: '创建时间', dataIndex: 'createdAt', width: 180 },
  ]

  return (
    <Table
      rowKey="taskId"
      columns={columns}
      dataSource={tasks}
      loading={loading}
      pagination={{ current: page, total, pageSize: 20, onChange: setPage }}
    />
  )
}
