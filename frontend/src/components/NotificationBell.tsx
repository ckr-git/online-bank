import { useEffect, useState, useCallback, useRef } from 'react'
import { Badge, Popover, List, Button, Empty } from 'antd'
import { BellOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { notificationApi, type Notification } from '@/api/notification'

const POLL_INTERVAL = 30000

export default function NotificationBell() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [count, setCount] = useState(0)
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [open, setOpen] = useState(false)
  const timerRef = useRef<ReturnType<typeof setInterval>>()

  const fetchCount = useCallback(async () => {
    try {
      const res = await notificationApi.getUnreadCount()
      if (res.data !== undefined) {
        setCount(res.data)
      }
    } catch {
      // ignore
    }
  }, [])

  const fetchRecent = useCallback(async () => {
    try {
      const res = await notificationApi.getUnread(1, 5)
      if (res.data?.records) {
        setNotifications(res.data.records)
      }
    } catch {
      // ignore
    }
  }, [])

  useEffect(() => {
    fetchCount()
    timerRef.current = setInterval(() => {
      if (!document.hidden) {
        fetchCount()
      }
    }, POLL_INTERVAL)
    return () => clearInterval(timerRef.current)
  }, [fetchCount])

  const handleOpenChange = (visible: boolean) => {
    setOpen(visible)
    if (visible) {
      fetchRecent()
    }
  }

  const handleMarkRead = async (id: number) => {
    await notificationApi.markRead(id)
    setNotifications((prev) => prev.filter((n) => n.id !== id))
    setCount((prev) => Math.max(0, prev - 1))
  }

  const content = (
    <div style={{ width: 320 }}>
      {notifications.length === 0 ? (
        <Empty description={t('notification.empty')} image={Empty.PRESENTED_IMAGE_SIMPLE} />
      ) : (
        <List
          dataSource={notifications}
          renderItem={(item) => (
            <List.Item
              style={{ cursor: 'pointer', padding: '8px 0' }}
              onClick={() => handleMarkRead(item.id)}
            >
              <List.Item.Meta title={item.title} description={item.content} />
            </List.Item>
          )}
        />
      )}
      <div style={{ textAlign: 'center', borderTop: '1px solid #f0f0f0', paddingTop: 8 }}>
        <Button
          type="link"
          onClick={() => {
            setOpen(false)
            navigate('/notifications')
          }}
        >
          {t('notification.viewAll', 'View All')}
        </Button>
      </div>
    </div>
  )

  return (
    <Popover
      content={content}
      title={t('notification.title')}
      trigger="click"
      open={open}
      onOpenChange={handleOpenChange}
      placement="bottomRight"
    >
      <Badge count={count} size="small" offset={[-2, 2]}>
        <BellOutlined style={{ fontSize: 18, cursor: 'pointer' }} />
      </Badge>
    </Popover>
  )
}
