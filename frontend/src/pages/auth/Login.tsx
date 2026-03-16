import { useState } from 'react'
import { Form, Input, Button, message } from 'antd'
import { useNavigate, Link } from 'react-router-dom'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/stores/userStore'
import { useSmsCode, PHONE_REGEX } from '@/hooks/useSmsCode'
import { authStyles } from './styles'
import type { LoginRequest } from '@/types/auth'

export default function Login() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const setToken = useUserStore((s) => s.setToken)
  const [form] = Form.useForm()
  const { countdown, sendCode } = useSmsCode(() => form.getFieldValue('phone'))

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
    <div style={authStyles.container}>
      <div style={authStyles.card}>
        <h1 style={authStyles.title}>在线银行</h1>
        <Form form={form} onFinish={handleSubmit} layout="vertical">
          <Form.Item
            name="phone"
            rules={[
              { required: true, message: '请输入手机号' },
              { pattern: PHONE_REGEX, message: '手机号格式错误' },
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
              suffix={(
                <Button
                  type="link"
                  disabled={countdown > 0}
                  onClick={sendCode}
                >
                  {countdown > 0 ? `${countdown}s` : '获取验证码'}
                </Button>
              )}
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

        <div style={authStyles.footer}>
          <Link to="/register">立即注册</Link>
        </div>
      </div>
    </div>
  )
}
