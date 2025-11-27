import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import '../App.css'

function Login() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    // Check for error in URL parameters
    const errorParam = searchParams.get('error')
    const messageParam = searchParams.get('message')
    
    if (errorParam) {
      if (errorParam === 'access_denied') {
        setError(messageParam || 'Access denied. Only employees with emails starting with "employee" can access this system.')
      } else if (errorParam === 'token_exchange_failed') {
        setError('Failed to authenticate. Please try again.')
      } else if (errorParam === 'email_not_found') {
        setError('Email not found in authentication token.')
      } else {
        setError('Authentication failed. Please try again.')
      }
    }

    // Check if user is already authenticated
    checkAuth()
  }, [searchParams])

  const checkAuth = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/auth/user', {
        credentials: 'include',
      })
      if (response.ok) {
        // User is already authenticated, redirect to home
        navigate('/')
      }
    } catch (error) {
      // Not authenticated, show login page
      console.log('User not authenticated')
    }
  }

  const handleGoogleLogin = () => {
    // Redirect to backend login endpoint which will redirect to Google
    window.location.href = 'http://localhost:8080/login'
  }

  return (
    <div style={{ 
      minHeight: '100vh', 
      display: 'flex', 
      alignItems: 'center', 
      justifyContent: 'center',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
    }}>
      <div className="card" style={{ maxWidth: '400px', width: '100%' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <h2 className="card-title" style={{ marginBottom: '0.5rem' }}>
            🏠 Hostel Management
          </h2>
          <p style={{ color: '#666' }}>Employee Login</p>
        </div>

        <div style={{ marginBottom: '1.5rem' }}>
          <button
            className="btn btn-primary"
            onClick={handleGoogleLogin}
            style={{
              width: '100%',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              gap: '0.5rem',
              padding: '1rem',
              fontSize: '1.1rem'
            }}
          >
            <svg width="20" height="20" viewBox="0 0 24 24">
              <path
                fill="currentColor"
                d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
              />
              <path
                fill="currentColor"
                d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
              />
              <path
                fill="currentColor"
                d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
              />
              <path
                fill="currentColor"
                d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
              />
            </svg>
            Sign in with Google
          </button>
        </div>

        {error && (
          <div style={{
            padding: '1rem',
            marginBottom: '1rem',
            backgroundColor: '#f8d7da',
            color: '#721c24',
            borderRadius: '5px',
            border: '1px solid #f5c6cb',
            fontSize: '0.9rem'
          }}>
            <strong>⚠️ Access Denied</strong>
            <p style={{ margin: '0.5rem 0 0 0' }}>{error}</p>
            <p style={{ margin: '0.5rem 0 0 0', fontSize: '0.85rem' }}>
              Your email must start with "employee" to access this system.
            </p>
          </div>
        )}

        <div style={{ 
          textAlign: 'center', 
          fontSize: '0.9rem', 
          color: '#666',
          marginTop: '1rem'
        }}>
          <p><strong>Employee Access Only</strong></p>
          <p style={{ fontSize: '0.85rem', marginTop: '0.5rem' }}>
            Only employees with emails starting with "employee" can access this system.
          </p>
        </div>
      </div>
    </div>
  )
}

export default Login

