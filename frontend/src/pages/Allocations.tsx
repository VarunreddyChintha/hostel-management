import { useState, useEffect } from 'react'
import { roomsApi, allocationsApi } from '../services/api'
import type { RoomAllocation, Room } from '../types'
import '../App.css'

function Allocations() {
  const [allocations, setAllocations] = useState<RoomAllocation[]>([])
  const [rooms, setRooms] = useState<Room[]>([])
  const [loading, setLoading] = useState(true)
  const [selectedRoomId, setSelectedRoomId] = useState<number | null>(null)
  const [showActiveOnly, setShowActiveOnly] = useState(true)

  useEffect(() => {
    loadRooms()
    loadAllAllocations()
  }, [])

  const loadRooms = async () => {
    try {
      const response = await roomsApi.getAll()
      setRooms(response.data)
    } catch (error) {
      console.error('Error loading rooms:', error)
    }
  }

  const loadAllAllocations = async () => {
    try {
      setLoading(true)
      const response = await allocationsApi.getAll()
      setAllocations(response.data)
    } catch (error) {
      console.error('Error loading allocations:', error)
      alert('Failed to load allocations')
    } finally {
      setLoading(false)
    }
  }

  const loadAllocations = async (roomId: number) => {
    try {
      setLoading(true)
      const response = await roomsApi.getAllocations(roomId)
      setAllocations(response.data)
    } catch (error) {
      console.error('Error loading allocations:', error)
      alert('Failed to load allocations')
    } finally {
      setLoading(false)
    }
  }

  const handleRoomChange = (roomId: number | null) => {
    setSelectedRoomId(roomId)
    if (roomId) {
      loadAllocations(roomId)
    } else {
      loadAllAllocations()
    }
  }

  const handleRelease = async (allocationId: number) => {
    if (!confirm('Are you sure you want to release this allocation?')) return
    try {
      await roomsApi.releaseAllocation(allocationId)
      if (selectedRoomId) {
        loadAllocations(selectedRoomId)
      } else {
        loadAllAllocations()
      }
      alert('Allocation released successfully!')
    } catch (error) {
      console.error('Error releasing allocation:', error)
      alert('Failed to release allocation')
    }
  }

  const filteredAllocations = showActiveOnly 
    ? allocations.filter(a => a.active) 
    : allocations

  if (loading) {
    return (
      <div className="card">
        <h2 className="card-title">Room Allocations</h2>
        <p>Loading...</p>
      </div>
    )
  }

  return (
    <div>
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Room Allocations</h2>
          <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <select
              className="form-input"
              style={{ width: '250px' }}
              value={selectedRoomId || ''}
              onChange={(e) => {
                const roomId = e.target.value ? parseInt(e.target.value) : null
                handleRoomChange(roomId)
              }}
            >
              <option value="">All Rooms</option>
              {rooms.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.hostel.name} - {room.blockName} - {room.roomNumber}
                </option>
              ))}
            </select>
            <label style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={showActiveOnly}
                onChange={(e) => setShowActiveOnly(e.target.checked)}
              />
              <span>Active Only</span>
            </label>
            <button
              className="btn btn-secondary"
              onClick={() => {
                setSelectedRoomId(null)
                setShowActiveOnly(true)
                loadAllAllocations()
              }}
            >
              Refresh
            </button>
          </div>
        </div>

        {filteredAllocations.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">📋</div>
            <p>
              {selectedRoomId 
                ? 'No allocations found for this room' 
                : 'No allocations found'}
            </p>
          </div>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Student</th>
                <th>Roll Number</th>
                <th>Email</th>
                <th>Hostel</th>
                <th>Room</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredAllocations.map((allocation) => (
                <tr key={allocation.id}>
                  <td>{allocation.id}</td>
                  <td>
                    {allocation.student.firstName} {allocation.student.lastName}
                  </td>
                  <td>{allocation.student.rollNumber}</td>
                  <td>{allocation.student.email}</td>
                  <td>{allocation.room.hostel.name}</td>
                  <td>
                    {allocation.room.blockName} - {allocation.room.roomNumber}
                  </td>
                  <td>{new Date(allocation.startDate).toLocaleDateString()}</td>
                  <td>
                    {allocation.endDate
                      ? new Date(allocation.endDate).toLocaleDateString()
                      : '-'}
                  </td>
                  <td>
                    <span
                      className={`status-badge ${
                        allocation.active ? 'status-active' : ''
                      }`}
                    >
                      {allocation.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    {allocation.active && (
                      <button
                        className="btn btn-danger"
                        onClick={() => handleRelease(allocation.id)}
                      >
                        Release
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}

export default Allocations

