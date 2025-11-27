import { useState, useEffect } from 'react'
import { studentAllocationApi } from '../services/api'
import type { Student, Room, RoomWithVacancy } from '../types'
import '../App.css'

function StudentAllocation() {
  const [unallocatedStudents, setUnallocatedStudents] = useState<Student[]>([])
  const [selectedStudent, setSelectedStudent] = useState<Student | null>(null)
  const [availableRooms, setAvailableRooms] = useState<RoomWithVacancy[]>([])
  const [loading, setLoading] = useState(true)
  const [loadingRooms, setLoadingRooms] = useState(false)
  const [showAllocateModal, setShowAllocateModal] = useState(false)
  const [selectedRoom, setSelectedRoom] = useState<Room | null>(null)
  const [allocatedBy, setAllocatedBy] = useState<string>('')

  useEffect(() => {
    loadUnallocatedStudents()
  }, [])

  const loadUnallocatedStudents = async () => {
    try {
      setLoading(true)
      const response = await studentAllocationApi.getUnallocatedStudents()
      setUnallocatedStudents(response.data)
    } catch (error) {
      console.error('Error loading unallocated students:', error)
      alert('Failed to load unallocated students')
    } finally {
      setLoading(false)
    }
  }

  const handleStudentClick = async (student: Student) => {
    try {
      setLoadingRooms(true)
      setSelectedStudent(student)
      const response = await studentAllocationApi.getAvailableRoomsForStudent(student.id)
      setAvailableRooms(response.data)
      setShowAllocateModal(true)
    } catch (error: any) {
      console.error('Error loading available rooms:', error)
      const errorMessage = error.response?.data?.message || error.message || 'Failed to load available rooms'
      alert(errorMessage)
      setLoadingRooms(false)
    } finally {
      setLoadingRooms(false)
    }
  }

  const handleAllocate = async (roomWithVacancy: RoomWithVacancy) => {
    if (!selectedStudent) return
    const room = roomWithVacancy.room
    
    if (!confirm(`Allocate ${selectedStudent.firstName} ${selectedStudent.lastName} to ${room.hostel.name} - ${room.blockName} - Room ${room.roomNumber}?`)) {
      return
    }

    try {
      await studentAllocationApi.allocateRoomToStudent(
        selectedStudent.id,
        room.id,
        allocatedBy ? parseInt(allocatedBy) : undefined
      )
      alert('Room allocated successfully!')
      setShowAllocateModal(false)
      setSelectedStudent(null)
      setSelectedRoom(null)
      setAvailableRooms([])
      setAllocatedBy('')
      loadUnallocatedStudents() // Refresh the list
    } catch (error: any) {
      console.error('Error allocating room:', error)
      const errorMessage = error.response?.data?.message || error.message || 'Failed to allocate room'
      alert(errorMessage)
    }
  }


  if (loading) {
    return (
      <div className="card">
        <h2 className="card-title">Student Room Allocation</h2>
        <p>Loading...</p>
      </div>
    )
  }

  return (
    <div>
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Student Room Allocation</h2>
          <button
            className="btn btn-secondary"
            onClick={loadUnallocatedStudents}
          >
            Refresh
          </button>
        </div>

        {unallocatedStudents.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">✅</div>
            <p>All students have been allocated rooms!</p>
          </div>
        ) : (
          <>
            <p style={{ marginBottom: '1rem', color: '#666' }}>
              Click on a student to see available rooms based on their gender.
            </p>
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Roll Number</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Gender</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {unallocatedStudents.map((student) => (
                  <tr key={student.id}>
                    <td>{student.id}</td>
                    <td>{student.rollNumber}</td>
                    <td>
                      {student.firstName} {student.lastName}
                    </td>
                    <td>{student.email}</td>
                    <td>
                      <span className={`status-badge ${student.gender === 'male' ? 'status-active' : 'status-occupied'}`}>
                        {student.gender || 'Not set'}
                      </span>
                    </td>
                    <td>
                      <button
                        className="btn btn-primary"
                        onClick={() => handleStudentClick(student)}
                      >
                        Allocate Room
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </>
        )}
      </div>

      {showAllocateModal && selectedStudent && (
        <div className="modal" onClick={() => {
          setShowAllocateModal(false)
          setSelectedStudent(null)
          setAvailableRooms([])
          setSelectedRoom(null)
        }}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '800px' }}>
            <div className="modal-header">
              <h3 className="modal-title">
                Allocate Room for {selectedStudent.firstName} {selectedStudent.lastName}
              </h3>
              <button
                className="close-btn"
                onClick={() => {
                  setShowAllocateModal(false)
                  setSelectedStudent(null)
                  setAvailableRooms([])
                  setSelectedRoom(null)
                }}
              >
                ×
              </button>
            </div>

            <div style={{ marginBottom: '1rem', padding: '1rem', background: '#f8f9fa', borderRadius: '5px' }}>
              <p><strong>Student:</strong> {selectedStudent.firstName} {selectedStudent.lastName}</p>
              <p><strong>Roll Number:</strong> {selectedStudent.rollNumber}</p>
              <p><strong>Gender:</strong> {selectedStudent.gender || 'Not set'}</p>
              {!selectedStudent.gender && (
                <p style={{ color: '#dc3545', marginTop: '0.5rem' }}>
                  ⚠️ Please set the student's gender before allocating a room.
                </p>
              )}
            </div>

            <div className="form-group" style={{ marginBottom: '1rem' }}>
              <label className="form-label">Allocated By (Employee ID - Optional)</label>
              <input
                type="number"
                className="form-input"
                value={allocatedBy}
                onChange={(e) => setAllocatedBy(e.target.value)}
                placeholder="Enter employee ID"
              />
            </div>

            {loadingRooms ? (
              <div style={{ textAlign: 'center', padding: '2rem' }}>
                <p>Loading available rooms...</p>
              </div>
            ) : availableRooms.length === 0 ? (
              <div className="empty-state">
                <div className="empty-state-icon">🚫</div>
                <p>No available rooms found for {selectedStudent.gender} students.</p>
                <p style={{ fontSize: '0.9rem', color: '#666', marginTop: '0.5rem' }}>
                  All rooms matching this gender are currently full.
                </p>
              </div>
            ) : (
              <>
                <p style={{ marginBottom: '1rem', fontWeight: 500 }}>
                  Available {selectedStudent.gender} rooms:
                </p>
                <div style={{ maxHeight: '400px', overflowY: 'auto' }}>
                  <table className="table">
                    <thead>
                      <tr>
                        <th>Hostel</th>
                        <th>Block</th>
                        <th>Room Number</th>
                        <th>Floor</th>
                        <th>Vacancy</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {availableRooms.map((roomWithVacancy) => {
                        const room = roomWithVacancy.room
                        return (
                          <tr key={room.id}>
                            <td>{room.hostel.name}</td>
                            <td>{room.blockName}</td>
                            <td>{room.roomNumber}</td>
                            <td>{room.floor}</td>
                            <td>
                              <span className={`status-badge ${roomWithVacancy.vacancy > 0 ? 'status-available' : 'status-full'}`}>
                                {roomWithVacancy.vacancy} available
                              </span>
                            </td>
                            <td>
                              <button
                                className="btn btn-primary"
                                onClick={() => handleAllocate(roomWithVacancy)}
                              >
                                Allocate
                              </button>
                            </td>
                          </tr>
                        )
                      })}
                    </tbody>
                  </table>
                </div>
              </>
            )}

            <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '1rem' }}>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setShowAllocateModal(false)
                  setSelectedStudent(null)
                  setAvailableRooms([])
                  setSelectedRoom(null)
                }}
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default StudentAllocation

