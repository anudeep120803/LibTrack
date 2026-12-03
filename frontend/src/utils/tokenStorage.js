const TOKEN_KEY = 'libtrack_access_token'

export function getToken() {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function saveToken(token) {
  sessionStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  sessionStorage.removeItem(TOKEN_KEY)
}

export function decodeToken(token) {
  try {
    const encodedPayload = token.split('.')[1]

    const base64 = encodedPayload
      .replace(/-/g, '+')
      .replace(/_/g, '/')

    const bytes = Uint8Array.from(
      atob(base64),
      (character) => character.charCodeAt(0)
    )

    return JSON.parse(
      new TextDecoder().decode(bytes)
    )
  } catch {
    return null
  }
}

export function getUserFromToken(token) {
  if (!token) {
    return null
  }

  const payload = decodeToken(token)

  if (
    !payload ||
    !payload.sub ||
    !Number.isFinite(payload.exp) ||
    payload.exp * 1000 <= Date.now() ||
    !Array.isArray(payload.roles)
  ) {
    return null
  }

  const roles = payload.roles.map(
    (role) => String(role).replace(/^ROLE_/, '')
  )

  return {
    email: payload.sub,
    roles,
    expiresAt: payload.exp * 1000,
  }
}