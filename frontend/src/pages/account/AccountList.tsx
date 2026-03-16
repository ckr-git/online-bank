import { useState, useEffect } from 'react'
import { Card, Row, Col, Statistic, Table, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { accountApi } from '@/api/account'
import type { Account, Transaction } from '@/types/account'

const accountTypeMap: Record<number, string> = {
  1: '活期账户',
  2: '定期账户',
}

export default function AccountList() {
  const [accounts, setAccounts] = useState<Account[]>([])
  const [transactions, setTransactions] = useState<Transaction[]>([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    fetchAccounts()
  }, [])

  const fetchAccounts = async () => {
    setLoading(true)
    try {
      const res = await accountApi.list()
      if (res.code === 200) {
        setAccounts(res.data || [])
        if (res.data?.length > 0) {
          fetchTransactions(res.data[0].id)
        }
      }
    } catch {
      message.error('获取账户失败')
    } finally {
      setLoading(false)
    }
  }

  const fetchTransactions = async (accountId: number) => {
    try {
      const res = await accountApi.transactions(accountId)
      if (res.code === 200) {
        setTransactions(res.data || [])
      }
    } catch {
      // ignore
    }
  }

  const totalBalance = accounts.reduce((sum, a) => sum + a.balance, 0)

  const columns = [
    { title: '交易时间', dataIndex: 'createdAt', key: 'createdAt',
      render: (v: string) => v ? new Date(v).toLocaleString('zh-CN') : '-' },
    { title: '交易类型', dataIndex: 'txType', key: 'txType',
      render: (t: number) => ['', '转账', '存款', '取款'][t] },
    { title: '金额', dataIndex: 'amount', key: 'amount',
      render: (v: number) => `¥${v.toFixed(2)}` },
    { title: '状态', dataIndex: 'status', key: 'status',
      render: (s: number) => ['', '处理中', '成功', '失败'][s] },
  ]

  return (
    <>
      <h2>账户总览</h2>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={8}>
          <Card><Statistic title="总资产" value={totalBalance} prefix="¥" precision={2} /></Card>
        </Col>
        {accounts.map((acc) => (
          <Col span={8} key={acc.id}>
            <Card hoverable onClick={() => navigate(`/account/${acc.id}`)}>
              <Statistic title={accountTypeMap[acc.accountType]} value={acc.balance} prefix="¥" precision={2} />
              <div style={{ color: '#999', marginTop: 8 }}>{acc.accountNo}</div>
            </Card>
          </Col>
        ))}
      </Row>
      <Card title="最近交易">
        <Table dataSource={transactions} columns={columns} rowKey="id" loading={loading} pagination={false} />
      </Card>
    </>
  )
}
