import { message } from 'antd'
import { authApi } from '@/api/auth'
import { useCountdown } from './useCountdown'

export const PHONE_REGEX = /^1[3-9]\d{9}$/

export function useSmsCode(getPhone: () => string) {
  const { countdown, start } = useCountdown()

  const sendCode = async () => {
    const phone = getPhone()
    if (!phone || !PHONE_REGEX.test(phone)) {
      message.error('请输入正确的手机号')
      return
    }
    try {
      await authApi.sendSmsCode(phone)
      message.success('验证码已发送')
      start(60)
    } catch {
      message.error('发送失败')
    }
  }

  return { countdown, sendCode }
}
