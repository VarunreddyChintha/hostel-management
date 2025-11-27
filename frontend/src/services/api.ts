import axios from 'axios'
import type { Student, Room, RoomAllocation, RoomWithVacancy } from '../types'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // Include cookies in requests
})

// Students API
export const studentsApi = {
  getAll: () => api.get<Student[]>('/students'),
  getById: (id: number) => api.get<Student>(`/students/${id}`),
  create: (student: Omit<Student, 'id'>) => api.post<Student>('/students', student),
  update: (id: number, student: Partial<Student>) => api.put<Student>(`/students/${id}`, student),
  delete: (id: number) => api.delete(`/students/${id}`),
  getAllocation: (id: number) => api.get<RoomAllocation>(`/students/${id}/allocation`),
}

// Rooms API
export const roomsApi = {
  getAll: () => api.get<Room[]>('/rooms'),
  getById: (id: number) => api.get<Room>(`/rooms/${id}`),
  create: (room: Omit<Room, 'id'>) => api.post<Room>('/rooms', room),
  update: (id: number, room: Partial<Room>) => api.put<Room>(`/rooms/${id}`, room),
  delete: (id: number) => api.delete(`/rooms/${id}`),
  getAvailable: () => api.get<Room[]>('/rooms/available'),
  getAllocations: (id: number) => api.get<RoomAllocation[]>(`/rooms/${id}/allocations`),
  allocate: (roomId: number, studentId: number, allocatedBy?: number) =>
    api.post<RoomAllocation>(`/rooms/${roomId}/allocations`, { studentId, allocatedBy }),
  releaseAllocation: (allocationId: number, note?: string) =>
    api.post(`/allocations/${allocationId}/release`, { note }),
}

// Allocations API
export const allocationsApi = {
  getAll: () => api.get<RoomAllocation[]>('/allocations'),
}

// Student Allocation API
export const studentAllocationApi = {
  getUnallocatedStudents: () => api.get<Student[]>('/student-allocation/unallocated-students'),
  getAvailableRoomsForStudent: (studentId: number) => api.get<RoomWithVacancy[]>(`/student-allocation/students/${studentId}/available-rooms`),
  allocateRoomToStudent: (studentId: number, roomId: number, allocatedBy?: number) => {
    const params = new URLSearchParams()
    params.append('roomId', roomId.toString())
    if (allocatedBy) {
      params.append('allocatedBy', allocatedBy.toString())
    }
    return api.post<RoomAllocation>(`/student-allocation/students/${studentId}/allocate?${params.toString()}`)
  },
}

export default api

