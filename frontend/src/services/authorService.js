import axiosClient from '../api/axiosClient'

export async function getAuthors(signal) {
  const response = await axiosClient.get(
    '/authors',
    { signal }
  )

  return response.data
}

export async function createAuthor(author) {
  const response = await axiosClient.post(
    '/authors',
    author
  )

  return response.data
}

export async function updateAuthor(id, author) {
  const response = await axiosClient.put(
    `/authors/${id}`,
    author
  )

  return response.data
}

export async function deleteAuthor(id) {
  await axiosClient.delete(`/authors/${id}`)
}