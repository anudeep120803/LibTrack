import axiosClient from '../api/axiosClient'

export async function getLoans(signal) {
  const response = await axiosClient.get(
    '/loans',
    { signal }
  )

  return response.data
}

export async function getLoanById(id, signal) {
  const response = await axiosClient.get(
    `/loans/${id}`,
    { signal }
  )

  return response.data
}

export async function getMyLoans(signal) {
  const response = await axiosClient.get(
    '/loans/me',
    { signal }
  )

  return response.data
}

export async function borrowBook(request) {
  const response = await axiosClient.post(
    '/loans',
    request
  )

  return response.data
}

export async function returnBook(id) {
  const response = await axiosClient.patch(
    `/loans/${id}/return`
  )

  return response.data
}