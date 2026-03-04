/**
 * JWT Token 工具函数
 * 注意：这只是简单的解析，不验证签名（签名验证由后端完成）
 */
export function parseJwt(token: string): any {
  try {
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch (e) {
    return null
  }
}

export function getUserIdFromToken(token: string | null): number | null {
  if (!token) return null
  const payload = parseJwt(token)
  return payload?.userId || null
}
