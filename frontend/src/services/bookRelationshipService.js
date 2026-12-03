import axiosClient from '../api/axiosClient'

export async function getBookRelationships(id, signal) {
  const response = await axiosClient.get(
    `/books/${id}/relationships`,
    { signal }
  )

  return response.data
}

export async function updateBookRelationships(
  id,
  relationships
) {
  const response = await axiosClient.put(
    `/books/${id}/relationships`,
    relationships
  )

  return response.data
}