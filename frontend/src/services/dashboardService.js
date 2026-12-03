import axiosClient from '../api/axiosClient'

export async function getStaffDashboard(signal) {
  const response = await axiosClient.get(
    '/dashboard/staff',
    { signal }
  )

  return response.data
}

export async function getMemberDashboard(signal) {
  const response = await axiosClient.get(
    '/dashboard/member',
    { signal }
  )

  return response.data
}