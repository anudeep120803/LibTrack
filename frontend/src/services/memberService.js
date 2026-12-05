import axiosClient from '../api/axiosClient'

export async function searchMembers(search, signal) {
  const response = await axiosClient.get(
    '/members',
    {
      params: {
        search: search.trim(),
      },
      signal,
    }
  )

  return response.data
}