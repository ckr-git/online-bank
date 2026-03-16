import { Timeline } from 'antd'
import { CheckCircleOutlined, ClockCircleOutlined, LoadingOutlined } from '@ant-design/icons'
import { useTranslation } from 'react-i18next'

interface WorkflowTimelineProps {
  steps: string[]
  currentStep: number
}

export default function WorkflowTimeline({ steps, currentStep }: WorkflowTimelineProps) {
  const { t } = useTranslation()

  const items = steps.map((step, index) => {
    const stepIndex = index + 1
    let color: string
    let dot: React.ReactNode | undefined

    if (stepIndex < currentStep) {
      color = 'green'
      dot = <CheckCircleOutlined />
    } else if (stepIndex === currentStep) {
      color = 'blue'
      dot = <LoadingOutlined />
    } else {
      color = 'gray'
      dot = <ClockCircleOutlined />
    }

    return { color, dot, children: step }
  })

  return <Timeline items={items} />
}
