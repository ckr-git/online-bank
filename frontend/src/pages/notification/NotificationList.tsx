import { useState, useEffect } from 'react'
import { Card, List, Tabs, Button, Tag, message, Empty } from 'antd'
import { useTranslation } from 'react-i18next'
import { notificationApi, type Notification, type PageResult } from '@/api/notification'
import dayjs from 'dayjs'

export default function NotificationList() {
  const { t } = useTranslation()
  const [tab, setTab] = useState<'unread' | 'all'>('unread')
  const [loading, setLoading] = useState(false)
  const [page, setPage] = useState(1)
  const [data, setData] = useState<PageResult<Notification>>({ records: [], total: 0, current: 1, size: 10 })

  const fetchData = async (pageNum: number, type: string) => {
    setLoading(true)
    try {
      const res = type === 'unread'
        ? await notificationApi.getUnread(pageNum, 10)
        : await notificationApi.getAll(pageNum, 10)
      if (res.data) {
        setData(res.data)
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData(page, tab)
  }, [page, tab])

  const handleMarkRead = async (id: number) => {
    await notificationApi.markRead(id)
    message.success(t('notification.markedRead', 'Marked as read'))
    fetchData(page, tab)
  }

  const handleMarkAllRead = async () => {
    await notificationApi.markAllRead()
    message.success(t('notification.allMarkedRead', 'All marked as read'))
    fetchData(page, tab)
  }

  return (
    <Card
      title={t('notification.title')}
      extra={
        tab === 'unread' && data.records.length > 0 && (
          <Button type="link" onClick={handleMarkAllRead}>
            {t('notification.markAllRead')}
          </Button>
        )
      }
    >
      <Tabs
        activeKey={tab}
        onChange={(key) => {
          setTab(key as 'unread' | 'all')
          setPage(1)
        }}
        items={[
          { key: 'unread', label: t('notification.unread', 'Unread') },
          { key: 'all', label: t('notification.all', 'All') },
        ]}
      />
      <List
        loading={loading}
        dataSource={data.records}
        locale={{ emptyText: <Empty description={t('notification.empty')} /> }}
        pagination={{
          current: page,
          total: data.total,
          pageSize: 10,
          onChange: setPage,
        }}
        renderItem={(item) => (
          <List.Item
            actions={
              item.status === 0
                ? [
                    <Button key="read" type="link" size="small" onClick={() => handleMarkRead(item.id)}>
                      {t('notification.markRead', 'Mark Read')}
                    </Button>,
                  ]
                : [<Tag key="read" color="default">{t('notification.read', 'Read')}</Tag>]
            }
          >
            <List.Item.Meta
              title={
                <span>
                  {item.status === 0 && <Tag color="blue">{t('notification.new', 'New')}</Tag>}
                  {item.title}
                </span>
              }
              description={
                <>
                  <div>{item.content}</div>
                  <div style={{ color: '#999', fontSize: 12, marginTop: 4 }}>
                    {dayjs(item.createdAt).format('YYYY-MM-DD HH:mm')}
                  </div>
                </>
              }
            />
          </List.Item>
        )}
      />
    </Card>
  )
}
