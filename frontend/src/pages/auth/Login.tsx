import { useState } from 'react'
import { Form, Input, Button, message } from 'antd'
import { useNavigate, Link } from 'react-router-dom'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/stores/userStore'
import type { LoginRequest } from '@/types/auth'

export default function Login() {
  const [loading, setLoading] = useState(false)
  const [countdown, setCountdown] = useState(0)
  const navigate = useNavigate()
  const setToken = useUserStore((s) => s.setToken)
  const [form] = Form.useForm()

  const handleSendCode = async () => {
    const phone = form.getFieldValue('phone')
    if (!phone || !/^1[3-9]\d{9}$/.test(phone)) {
      message.error('请输入正确的手机号')
      return
    }
    try {
      await authApi.sendSmsCode(phone)
      message.success('验证码已发送')
      setCountdown(60)
      const timer = setInterval(() => {
        setCountdown((c) => {
          if (c <= 1) {
            clearInterval(timer)
            return 0
          }
          return c - 1
        })
      }, 1000)
    } catch {
      message.error('发送失败')
    }
  }

  const handleSubmit = async (values: LoginRequest) => {
    setLoading(true)
    try {
      const res = await authApi.login(values)
      if (res.code === 200) {
        setToken(res.data.token)
        message.success('登录成功')
        navigate('/account')
      } else {
        message.error(res.message)
      }
    } catch (e: any) {
      message.error(e.message || '登录失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h1 style={styles.title}>在线银行</h1>
        <Form form={form} onFinish={handleSubmit} layout="vertical">
          <Form.Item
            name="phone"
            rules={[
              { required: true, message: '请输入手机号' },
              { pattern: /^1[3-9]\d{9}$/, message: '手机号格式错误' },
            ]}
          >
            <Input placeholder="手机号" size="large" />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码' }]}
          >
            <Input.Password placeholder="密码" size="large" />
          </Form.Item>

          <Form.Item
            name="smsCode"
            rules={[{ required: true, message: '请输入验证码' }]}
          >
            <Input
              placeholder="验证码"
              size="large"
              suffix={
                <Button
                  type="link"
                  disabled={countdown > 0}
                  onClick={handleSendCode}
                >
                  {countdown > 0 ? `${countdown}s` : '获取验证码'}
                </Button>
              }
            />
          </Form.Item>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              loading={loading}
              block
              size="large"
            >
              登录
            </Button>
          </Form.Item>
        </Form>

        <div style={styles.footer}>
          <Link to="/register">立即注册</Link>
        </div>
      </div>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    background: '#f0f2f5',
  },
  card: {
    width: 400,
    padding: 40,
    background: '#fff',
    borderRadius: 8,
    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
  },
  title: {
    textAlign: 'center',
    marginBottom: 32,
    color: '#1890ff',
  },
  footer: {
    textAlign: 'center',
  },
}
