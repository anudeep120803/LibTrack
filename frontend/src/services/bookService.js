import axiosClient from '../api/axiosClient'

export async function getBooks(params, signal) {
  const response = await axiosClient.get('/books', {
    params,
    signal,
  })

  return response.data
}

export async function getBookById(id, signal) {
  const response = await axiosClient.get(
    `/books/${id}`,
    { signal }
  )

  return response.data
}

export async function createBook(book) {
  const response = await axiosClient.post(
    '/books',
    book
  )

  return response.data
}

export async function updateBook(id, book) {
  const response = await axiosClient.put(
    `/books/${id}`,
    book
  )

  return response.data
}

export async function deleteBook(id) {
  await axiosClient.delete(`/books/${id}`)
}

export async function getBookAvailability(id, signal) {
  const response = await axiosClient.get(
    `/books/${id}/availability`,
    { signal }
  )

  return response.data
}