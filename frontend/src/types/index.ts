export interface Student {
  id: number
  rollNumber: string
  firstName: string
  lastName: string
  email: string
  gender?: string
}

export interface Room {
  id: number
  hostel: {
    id: number
    name: string
  }
  blockName: string
  floor: number
  roomNumber: string
  capacity: number
  gender: string
  status: string
}

export interface RoomAllocation {
  id: number
  student: Student
  room: Room
  allocatedBy: number | null
  startDate: string
  endDate: string | null
  active: boolean
  note: string | null
}

export interface Hostel {
  id: number
  name: string
  address: string
  totalFloors: number
}

export interface RoomWithVacancy {
  room: Room
  vacancy: number
  occupancy: number
  capacity: number
}

