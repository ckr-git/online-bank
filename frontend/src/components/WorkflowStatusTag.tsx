import { Tag } from 'antd'
import { useTranslation } from 'react-i18next'

const STATUS_CONFIG: Record<string, { color: string; key: string }> = {
  PENDING_REVIEW: { color: 'processing', key: 'workflow.status.PENDING_REVIEW' },
  RISK_CHECK: { color: 'warning', key: 'workflow.status.RISK_CHECK' },
  MANAGER_REVIEW: { color: 'purple', key: 'workflow.status.MANAGER_REVIEW' },
  APPROVED: { color: 'success', key: 'workflow.status.APPROVED' },
  REJECTED: { color: 'error', key: 'workflow.status.REJECTED' },
}

interface WorkflowStatusTagProps {
  status: string | number
  statusName?: string
}

export default function WorkflowStatusTag({ status, statusName }: WorkflowStatusTagProps) {
  const { t } = useTranslation()

  const statusStr = String(status)
  const config = STATUS_CONFIG[statusStr]

  if (config) {
    return <Tag color={config.color}>{t(config.key)}</Tag>
  }

  return <Tag>{statusName || statusStr}</Tag>
}
