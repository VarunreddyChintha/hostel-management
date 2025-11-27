import { BrowserRouter as Router, Routes, Route, Link, useNavigate } from 'react-router-dom'
import { useEffect, useState } from 'react'
import Students from './pages/Students'
import Rooms from './pages/Rooms'
import Allocations from './pages/Allocations'
import StudentAllocation from './pages/StudentAllocation'
import Login from './pages/Login'
import './App.css'

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState<boolean | null>(null)
  const navigate = useNavigate()

  useEffect(() => {
    checkAuth()
  }, [])

  const checkAuth = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/auth/user', {
        credentials: 'include',
      })
      if (response.ok) {
        setIsAuthenticated(true)
      } else {
        setIsAuthenticated(false)
        navigate('/login')
      }
    } catch (error) {
      setIsAuthenticated(false)
      navigate('/login')
    }
  }

  if (isAuthenticated === null) {
    return <div className="card">Loading...</div>
  }

  if (!isAuthenticated) {
    return null
  }

  return <>{children}</>
}

function AppContent() {
  const [user, setUser] = useState<any>(null)
  const navigate = useNavigate()

  useEffect(() => {
    fetchUser()
  }, [])

  const fetchUser = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/auth/user', {
        credentials: 'include',
      })
      if (response.ok) {
        const userData = await response.json()
        setUser(userData)
      }
    } catch (error) {
      console.error('Error fetching user:', error)
    }
  }

  const handleSignout = async () => {
    try {
      await fetch('http://localhost:8080/signout', {
        method: 'POST',
        credentials: 'include',
      })
      setUser(null)
      navigate('/login')
    } catch (error) {
      console.error('Error signing out:', error)
    }
  }

  return (
    <div className="app">
      <nav className="navbar">
        <div className="nav-container">
          <h1 className="nav-title">🏠 Hostel Management System</h1>
          <div style={{ display: 'flex', alignItems: 'center', gap: '2rem' }}>
            <div className="nav-links">
              <Link to="/" className="nav-link">Students</Link>
              <Link to="/rooms" className="nav-link">Rooms</Link>
              <Link to="/allocations" className="nav-link">Allocations</Link>
              <Link to="/student-allocation" className="nav-link">Allocate Students</Link>
            </div>
            {user && (
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <span style={{ fontSize: '0.9rem' }}>
                  {user.email || user.name || 'Employee'}
                </span>
                <button
                  onClick={handleSignout}
                  className="btn btn-secondary"
                  style={{ padding: '0.5rem 1rem', fontSize: '0.9rem' }}
                >
                  Sign Out
                </button>
              </div>
            )}
          </div>
        </div>
      </nav>

      <main className="main-content">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <Students />
              </ProtectedRoute>
            }
          />
          <Route
            path="/rooms"
            element={
              <ProtectedRoute>
                <Rooms />
              </ProtectedRoute>
            }
          />
          <Route
            path="/allocations"
            element={
              <ProtectedRoute>
                <Allocations />
              </ProtectedRoute>
            }
          />
          <Route
            path="/student-allocation"
            element={
              <ProtectedRoute>
                <StudentAllocation />
              </ProtectedRoute>
            }
          />
        </Routes>
      </main>
    </div>
  )
}

function App() {
  return (
    <Router>
      <AppContent />
    </Router>
  )
}

export default App

