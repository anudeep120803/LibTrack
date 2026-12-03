import axiosClient from '../api/axiosClient'

export async function getInventoryBooks(signal) {
  const response = await axiosClient.get('/books', {
    signal,
  })

  return response.data
}

export async function getBookCopies(bookId, signal) {
  const response = await axiosClient.get(
    `/inventory/books/${bookId}/copies`,
    { signal }
  )

  return response.data
}

export async function getBookCopyById(id, signal) {
  const response = await axiosClient.get(
    `/inventory/copies/${id}`,
    { signal }
  )

  return response.data
}

export async function createBookCopy(copy) {
  const response = await axiosClient.post(
    '/inventory/copies',
    copy
  )

  return response.data
}