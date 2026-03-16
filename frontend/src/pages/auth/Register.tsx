import { useState } from 'react'
import { Form, Input, Button, message } from 'antd'
import { useNavigate, Link } from 'react-router-dom'
import { authApi } from '@/api/auth'
import { useSmsCode, PHONE_REGEX } from '@/hooks/useSmsCode'
import { authStyles } from './styles'
import type { RegisterRequest } from '@/types/auth'

export default function Register() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const [form] = Form.useForm()
  const { countdown, sendCode } = useSmsCode(() => form.getFieldValue('phone'))

  const handleSubmit = async (values: RegisterRequest) => {
    setLoading(true)
    try {
      const res = await authApi.register(values)
      if (res.code === 200) {
        message.success('注册成功，请登录')
        navigate('/login')
      } else {
        message.error(res.message)
      }
    } catch (e: any) {
      message.error(e.message || '注册失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={authStyles.container}>
      <div style={authStyles.card}>
        <h1 style={authStyles.title}>用户注册</h1>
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
            name="realName"
            rules={[{ required: true, message: '请输入真实姓名' }]}
          >
            <Input placeholder="真实姓名" size="large" />
          </Form.Item>

          <Form.Item
            name="idCard"
            rules={[
              { required: true, message: '请输入身份证号' },
              { pattern: /^\d{17}[\dXx]$/, message: '身份证号格式错误' },
            ]}
          >
            <Input placeholder="身份证号" size="large" />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[
              { required: true, message: '请输入密码' },
              {
                pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,20}$/,
                message: '密码需8-20位，含大小写字母、数字和特殊字符',
              },
            ]}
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
              注册
            </Button>
          </Form.Item>
        </Form>

        <div style={authStyles.footer}>
          已有账号？<Link to="/login">立即登录</Link>
        </div>
      </div>
    </div>
  )
}
