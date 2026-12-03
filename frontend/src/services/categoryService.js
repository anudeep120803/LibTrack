import axiosClient from '../api/axiosClient'

export async function getCategories(signal) {
  const response = await axiosClient.get(
    '/categories',
    { signal }
  )

  return response.data
}

export async function createCategory(category) {
  const response = await axiosClient.post(
    '/categories',
    category
  )

  return response.data
}

export async function updateCategory(id, category) {
  const response = await axiosClient.put(
    `/categories/${id}`,
    category
  )

  return response.data
}

export async function deleteCategory(id) {
  await axiosClient.delete(`/categories/${id}`)
}