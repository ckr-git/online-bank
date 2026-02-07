import { useState, useEffect } from 'react'
import { Card, Statistic, Table, message, Button } from 'antd'
import { useParams, useNavigate } from 'react-router-dom'
import { accountApi } from '@/api/account'
import type { Account, Transaction } from '@/types/account'

const accountTypeMap: Record<number, string> = {
  1: '活期账户',
  2: '定期账户',
}

export default function AccountDetail() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [account, setAccount] = useState<Account | null>(null)
  const [transactions, setTransactions] = useState<Transaction[]>([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (id) {
      fetchAccount(Number(id))
      fetchTransactions(Number(id))
    }
  }, [id])

  const fetchAccount = async (accountId: number) => {
    try {
      const res = await accountApi.detail(accountId)
      if (res.code === 200) {
        setAccount(res.data)
      }
    } catch {
      message.error('获取账户失败')
    }
  }

  const fetchTransactions = async (accountId: number) => {
    setLoading(true)
    try {
      const res = await accountApi.transactions(accountId)
      if (res.code === 200) {
        setTransactions(res.data || [])
      }
    } catch {
      // ignore
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    { title: '交易时间', dataIndex: 'createdAt', key: 'createdAt' },
    { title: '交易号', dataIndex: 'txNo', key: 'txNo' },
    { title: '类型', dataIndex: 'txType', key: 'txType',
      render: (t: number) => ['', '转账', '存款', '取款'][t] },
    { title: '金额', dataIndex: 'amount', key: 'amount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '状态', dataIndex: 'status', key: 'status',
      render: (s: number) => ['', '处理中', '成功', '失败'][s] },
    { title: '备注', dataIndex: 'remark', key: 'remark' },
  ]

  if (!account) return null

  return (
    <div style={{ padding: 24, background: '#f0f2f5', minHeight: '100vh' }}>
      <Button onClick={() => navigate('/account')} style={{ marginBottom: 16 }}>
        返回
      </Button>
      <Card style={{ marginBottom: 24 }}>
        <Statistic
          title={accountTypeMap[account.accountType]}
          value={account.balance}
          prefix="¥"
          precision={2}
        />
        <div style={{ color: '#999', marginTop: 8 }}>
          账号: {account.accountNo}
        </div>
      </Card>
      <Card title="交易明细">
        <Table
          dataSource={transactions}
          columns={columns}
          rowKey="id"
          loading={loading}
        />
      </Card>
    </div>
  )
}
