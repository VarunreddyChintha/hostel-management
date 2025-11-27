# Testing Google OAuth2 Authentication

## ✅ Configuration Complete

Your Google OAuth2 credentials have been configured:
- **Client ID**: `661894910438-fguqrga3s3nm5j57agrugftcoknlbteu.apps.googleusercontent.com`
- **Redirect URI**: `http://localhost:8080/oauth2/callback`

## ⚠️ Important: Verify Google Console Settings

Before testing, ensure in [Google Cloud Console](https://console.cloud.google.com/):

1. **Authorized JavaScript origins**: `http://localhost:8080`
2. **Authorized redirect URIs**: `http://localhost:8080/oauth2/callback` (must match exactly)

## 🧪 Testing Steps

### 1. Start the Backend
```bash
./mvnw spring-boot:run
```

Wait for: `Started HostelManagementApplication`

### 2. Start the Frontend
```bash
cd frontend
npm run dev
```

### 3. Test the OAuth Flow

1. Open browser: `http://localhost:3000`
2. You should be redirected to the login page
3. Click **"Sign in with Google"**
4. You'll be redirected to Google's login page
5. Sign in with your Google account
6. Grant permissions if prompted
7. You'll be redirected back to the application
8. You should now be logged in and see your email in the navbar

### 4. Test Protected Endpoints

Once logged in, try accessing:
- Students page: `http://localhost:3000/`
- Rooms page: `http://localhost:3000/rooms`
- Allocations page: `http://localhost:3000/allocations`

All should work without redirecting to login.

### 5. Test Logout

1. Click **"Sign Out"** in the navbar
2. You should be redirected to the login page
3. Try accessing any page - should redirect to login

## 🔍 Troubleshooting

### "Redirect URI mismatch" error
- Check Google Console: Redirect URI must be exactly `http://localhost:8080/oauth2/callback`
- No trailing slashes, must match exactly

### "Invalid client" error
- Verify Client ID and Secret in `application.properties`
- Make sure there are no extra spaces

### Cookie not being set
- Check browser console for CORS errors
- Ensure `withCredentials: true` is set in API calls
- Try in incognito mode to avoid cookie conflicts

### Token validation fails
- Check backend logs for token validation errors
- Ensure Google's tokeninfo endpoint is accessible
- Token might have expired (try logging in again)

## 📝 Expected Behavior

**Before Login:**
- All routes redirect to `/login`
- API calls return 401 Unauthorized

**After Login:**
- ID token stored in HTTP-only cookie
- Access token stored in server session
- All API calls include cookie automatically
- User email displayed in navbar

**After Logout:**
- Cookie deleted
- Session invalidated
- Redirected to login page

## 🎯 Quick Test Commands

```bash
# Test login endpoint
curl http://localhost:8080/login

# Test auth status (should return 401 if not logged in)
curl -v http://localhost:8080/api/auth/user

# Test protected endpoint (should return 401 if not logged in)
curl -v http://localhost:8080/api/students
```

