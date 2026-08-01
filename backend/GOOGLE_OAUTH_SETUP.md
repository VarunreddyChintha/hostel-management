
# Google OAuth2 Setup Guide

This guide will help you set up Google OAuth2 authentication for the Hostel Management System.

## Step 1: Create Google OAuth2 Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Navigate to **APIs & Services** > **Credentials**
4. Click **Create Credentials** > **OAuth client ID**
5. If prompted, configure the OAuth consent screen:
   - Choose **External** (unless you have a Google Workspace)
   - Fill in the required information (App name, User support email, Developer contact)
   - Add scopes: `openid`, `email`, `profile`
   - Add test users if needed (for testing before verification)
6. Create OAuth client ID:
   - Application type: **Web application**
   - Name: **Hostel Management System**
   - Authorized JavaScript origins: `http://localhost:8080`
   - Authorized redirect URIs: `http://localhost:8080/oauth2/callback`
7. Click **Create**
8. Copy the **Client ID** and **Client Secret**

## Step 2: Configure Application Properties

Update `src/main/resources/application.properties`:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID_HERE
spring.security.oauth2.client.registration.google.client-secret=YOUR_CLIENT_SECRET_HERE
spring.security.oauth2.client.registration.google.redirect-uri=http://localhost:8080/oauth2/callback
```

Replace `YOUR_CLIENT_ID_HERE` and `YOUR_CLIENT_SECRET_HERE` with your actual credentials.

## Step 3: OAuth Flow

### Login Process:
1. User clicks "Sign in with Google" on the frontend
2. Frontend redirects to `/login` endpoint
3. Backend redirects to Google OAuth consent screen
4. User authenticates with Google
5. Google redirects back to `/oauth2/callback` with authorization code
6. Backend exchanges code for tokens (ID token, access token, refresh token)
7. Tokens are stored:
   - ID token → HTTP-only cookie
   - Access token → Server session
   - Refresh token → Server session
8. User is redirected to frontend homepage

### Token Validation:
- Every protected API request goes through `JwtAuthenticationFilter`
- Filter extracts ID token from cookie
- Token is validated with Google's tokeninfo endpoint
- If valid, request proceeds; if invalid, returns 401 Unauthorized

### Logout:
- User clicks "Sign Out"
- Frontend calls `/signout` endpoint
- ID token cookie is deleted
- Session is invalidated (removes access/refresh tokens)

## Step 4: Production Considerations

For production deployment:

1. **HTTPS**: Update redirect URIs to use HTTPS
2. **Secure Cookies**: Set `idTokenCookie.setSecure(true)` in `OAuthController`
3. **CORS**: Update allowed origins in `SecurityConfig`
4. **State Parameter**: Use secure random state for CSRF protection
5. **Token Refresh**: Implement refresh token logic for long sessions
6. **Error Handling**: Add proper error pages and user feedback

## Testing

1. Start the backend: `./mvnw spring-boot:run`
2. Start the frontend: `cd frontend && npm run dev`
3. Navigate to `http://localhost:3000`
4. You should be redirected to login page
5. Click "Sign in with Google"
6. Complete Google authentication
7. You should be redirected back and logged in

## Troubleshooting

- **"Redirect URI mismatch"**: Ensure redirect URI in Google Console exactly matches `http://localhost:8080/oauth2/callback`
- **"Invalid client"**: Check that client ID and secret are correct in `application.properties`
- **Cookie not set**: Ensure `withCredentials: true` in axios config and CORS allows credentials
- **Token validation fails**: Check that token hasn't expired and Google's tokeninfo endpoint is accessible

