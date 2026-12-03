import axiosClient from '../api/axiosClient'

export async function getUsers(
  {
    page = 0,
    size = 10,
    sortBy = 'id',
    sortDir = 'asc',
    search = '',
    role = '',
    enabled = '',
  } = {},
  signal
) {
  const params = {
    page,
    size,
    sortBy,
    sortDir,
    search,
  }

  if (role) {
    params.role = role
  }

  if (enabled !== '' && enabled != null) {
    params.enabled =
      enabled === true || enabled === 'true'
  }

  const response = await axiosClient.get(
    '/admin/users',
    {
      params,
      signal,
    }
  )

  return response.data
}

export async function getUserById(id, signal) {
  const response = await axiosClient.get(
    `/admin/users/${id}`,
    { signal }
  )

  return response.data
}

export async function createLibrarian(request) {
  const response = await axiosClient.post(
    '/admin/librarians',
    request
  )

  return response.data
}

export async function updateUserStatus(id, enabled) {
  const response = await axiosClient.patch(
    `/admin/users/${id}/status`,
    { enabled }
  )

  return response.data
}