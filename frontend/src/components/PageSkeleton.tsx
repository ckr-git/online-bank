import { Skeleton, Card } from 'antd'

interface PageSkeletonProps {
  rows?: number
}

export default function PageSkeleton({ rows = 5 }: PageSkeletonProps) {
  return (
    <Card>
      <Skeleton active paragraph={{ rows }} />
    </Card>
  )
}
