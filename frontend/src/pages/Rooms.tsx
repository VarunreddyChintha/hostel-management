import { useState, useEffect } from 'react'
import { roomsApi, allocationsApi } from '../services/api'
import type { Room, RoomAllocation } from '../types'
import '../App.css'

function Rooms() {
  const [rooms, setRooms] = useState<Room[]>([])
  const [allocations, setAllocations] = useState<RoomAllocation[]>([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [showAllocateModal, setShowAllocateModal] = useState(false)
  const [selectedRoom, setSelectedRoom] = useState<Room | null>(null)
  const [editingRoom, setEditingRoom] = useState<Room | null>(null)
  const [formData, setFormData] = useState({
    hostelId: '',
    blockName: '',
    floor: '',
    roomNumber: '',
    capacity: '',
    gender: 'male',
    status: 'available',
  })
  const [allocateData, setAllocateData] = useState({
    studentId: '',
    allocatedBy: '',
  })

  useEffect(() => {
    loadRooms()
    loadAllocations()
  }, [])

  const loadRooms = async () => {
    try {
      const response = await roomsApi.getAll()
      setRooms(response.data)
    } catch (error) {
      console.error('Error loading rooms:', error)
      alert('Failed to load rooms')
    } finally {
      setLoading(false)
    }
  }

  const loadAllocations = async () => {
    try {
      const response = await allocationsApi.getAll()
      setAllocations(response.data)
    } catch (error) {
      console.error('Error loading allocations:', error)
    }
  }

  const getRoomOccupancy = (roomId: number): number => {
    return allocations.filter(
      (alloc) => alloc.room.id === roomId && alloc.active
    ).length
  }

  const getRoomStatus = (room: Room): string => {
    const occupancy = getRoomOccupancy(room.id)
    if (occupancy >= room.capacity) {
      return 'full'
    }
    return room.status || 'available'
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      const roomData = {
        hostel: { id: parseInt(formData.hostelId) },
        blockName: formData.blockName,
        floor: parseInt(formData.floor),
        roomNumber: formData.roomNumber,
        capacity: parseInt(formData.capacity),
        gender: formData.gender,
        status: formData.status,
      }
      if (editingRoom) {
        await roomsApi.update(editingRoom.id, roomData)
      } else {
        await roomsApi.create(roomData as any)
      }
      setShowModal(false)
      setEditingRoom(null)
      resetForm()
      loadRooms()
    } catch (error) {
      console.error('Error saving room:', error)
      alert('Failed to save room')
    }
  }

  const handleAllocate = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!selectedRoom) return
    try {
      await roomsApi.allocate(
        selectedRoom.id,
        parseInt(allocateData.studentId),
        allocateData.allocatedBy ? parseInt(allocateData.allocatedBy) : undefined
      )
      setShowAllocateModal(false)
      setSelectedRoom(null)
      setAllocateData({ studentId: '', allocatedBy: '' })
      loadRooms()
      loadAllocations()
      alert('Room allocated successfully!')
    } catch (error: any) {
      console.error('Error allocating room:', error)
      alert(error.response?.data?.message || 'Failed to allocate room')
    }
  }

  const handleEdit = (room: Room) => {
    setEditingRoom(room)
    setFormData({
      hostelId: room.hostel.id.toString(),
      blockName: room.blockName,
      floor: room.floor.toString(),
      roomNumber: room.roomNumber,
      capacity: room.capacity.toString(),
      gender: room.gender,
      status: room.status,
    })
    setShowModal(true)
  }

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this room?')) return
    try {
      await roomsApi.delete(id)
      loadRooms()
      loadAllocations()
    } catch (error) {
      console.error('Error deleting room:', error)
      alert('Failed to delete room')
    }
  }

  const openAllocateModal = (room: Room) => {
    setSelectedRoom(room)
    setShowAllocateModal(true)
  }

  const resetForm = () => {
    setFormData({
      hostelId: '',
      blockName: '',
      floor: '',
      roomNumber: '',
      capacity: '',
      gender: 'male',
      status: 'available',
    })
  }

  const openNewModal = () => {
    setEditingRoom(null)
    resetForm()
    setShowModal(true)
  }

  if (loading) {
    return <div className="card">Loading...</div>
  }

  return (
    <div>
      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Rooms</h2>
          <button className="btn btn-primary" onClick={openNewModal}>
            + Add Room
          </button>
        </div>

        {rooms.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">🏠</div>
            <p>No rooms found</p>
          </div>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Hostel</th>
                <th>Block</th>
                <th>Floor</th>
                <th>Room Number</th>
                <th>Occupancy</th>
                <th>Gender</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rooms.map((room) => (
                <tr key={room.id}>
                  <td>{room.id}</td>
                  <td>{room.hostel.name}</td>
                  <td>{room.blockName}</td>
                  <td>{room.floor}</td>
                  <td>{room.roomNumber}</td>
                  <td>
                    {getRoomOccupancy(room.id)} / {room.capacity}
                  </td>
                  <td>{room.gender}</td>
                  <td>
                    <span className={`status-badge status-${getRoomStatus(room)}`}>
                      {getRoomStatus(room) === 'full' ? 'Full' : getRoomStatus(room)}
                    </span>
                  </td>
                  <td>
                    {getRoomOccupancy(room.id) < room.capacity ? (
                      <button
                        className="btn btn-primary"
                        onClick={() => openAllocateModal(room)}
                        style={{ marginRight: '0.5rem' }}
                      >
                        Allocate
                      </button>
                    ) : (
                      <button
                        className="btn btn-primary"
                        disabled
                        style={{ marginRight: '0.5rem', opacity: 0.5, cursor: 'not-allowed' }}
                        title="Room is full"
                      >
                        Allocate
                      </button>
                    )}
                    <button
                      className="btn btn-secondary"
                      onClick={() => handleEdit(room)}
                      style={{ marginRight: '0.5rem' }}
                    >
                      Edit
                    </button>
                    <button
                      className="btn btn-danger"
                      onClick={() => handleDelete(room.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <div className="modal" onClick={() => setShowModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">
                {editingRoom ? 'Edit Room' : 'Add New Room'}
              </h3>
              <button className="close-btn" onClick={() => setShowModal(false)}>
                ×
              </button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Hostel ID</label>
                  <input
                    type="number"
                    className="form-input"
                    value={formData.hostelId}
                    onChange={(e) => setFormData({ ...formData, hostelId: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Block Name</label>
                  <input
                    type="text"
                    className="form-input"
                    value={formData.blockName}
                    onChange={(e) => setFormData({ ...formData, blockName: e.target.value })}
                    required
                  />
                </div>
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Floor</label>
                  <input
                    type="number"
                    className="form-input"
                    value={formData.floor}
                    onChange={(e) => setFormData({ ...formData, floor: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Room Number</label>
                  <input
                    type="text"
                    className="form-input"
                    value={formData.roomNumber}
                    onChange={(e) => setFormData({ ...formData, roomNumber: e.target.value })}
                    required
                  />
                </div>
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Capacity</label>
                  <input
                    type="number"
                    className="form-input"
                    value={formData.capacity}
                    onChange={(e) => setFormData({ ...formData, capacity: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Gender</label>
                  <select
                    className="form-input"
                    value={formData.gender}
                    onChange={(e) => setFormData({ ...formData, gender: e.target.value })}
                    required
                  >
                    <option value="male">Male</option>
                    <option value="female">Female</option>
                  </select>
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Status</label>
                <select
                  className="form-input"
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                  required
                >
                  <option value="available">Available</option>
                  <option value="occupied">Occupied</option>
                  <option value="maintenance">Maintenance</option>
                </select>
              </div>
              <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowModal(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editingRoom ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showAllocateModal && selectedRoom && (
        <div className="modal" onClick={() => setShowAllocateModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">Allocate Room {selectedRoom.roomNumber}</h3>
              <button className="close-btn" onClick={() => setShowAllocateModal(false)}>
                ×
              </button>
            </div>
            <form onSubmit={handleAllocate}>
              <div className="form-group">
                <label className="form-label">Student ID</label>
                <input
                  type="number"
                  className="form-input"
                  value={allocateData.studentId}
                  onChange={(e) => setAllocateData({ ...allocateData, studentId: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Allocated By (Employee ID - Optional)</label>
                <input
                  type="number"
                  className="form-input"
                  value={allocateData.allocatedBy}
                  onChange={(e) => setAllocateData({ ...allocateData, allocatedBy: e.target.value })}
                />
              </div>
              <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowAllocateModal(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Allocate
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}

export default Rooms

