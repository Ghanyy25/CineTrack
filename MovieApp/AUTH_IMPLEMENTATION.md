# Authentication System Implementation

## Overview
Implemented a complete login and register system using SharedPreferences for local authentication in the MovieApp (CineTrack) project.

## Components Created

### 1. Model Classes
**File:** `model/User.java`
- User model with email, password, username, and createdAt fields
- Getters and setters for all properties

### 2. Authentication Manager
**File:** `utils/AuthPreferences.java`
- Manages user authentication using SharedPreferences
- Key features:
  - Register new users
  - Login/Logout functionality
  - User authentication
  - Check if user is logged in
  - Get current logged-in user info
  - Internal UserDatabase class to store multiple users

### 3. Login Activity
**File:** `activity/LoginActivity.java`
- User login interface
- Email and password validation
- Automatic redirect to MainActivity if already logged in
- Automatic redirect to LoginActivity if not logged in
- Navigation to register page

**Layout:** `activity_login.xml`
- Material Design UI
- Email input field with validation
- Password input field with toggle visibility
- Error message display
- Login button
- Register link
- Logo and branding

### 4. Register Activity
**File:** `activity/RegisterActivity.java`
- User registration interface
- Form validation:
  - Username (minimum 3 characters)
  - Email (valid email format)
  - Password (minimum 6 characters)
  - Password confirmation (must match)
- Prevent duplicate email registration
- Navigation back to login

**Layout:** `activity_register.xml`
- Material Design UI
- Username input field
- Email input field
- Password input field with toggle visibility
- Confirm password field
- Error message display
- Register button
- Back button

### 5. Updated Components

#### MainActivity.java
- Added authentication check
- Redirects to LoginActivity if not logged in
- Only shows main app if user is authenticated

#### SettingsFragment.java & fragment_settings.xml
- Added logout button (red color #CF6679)
- Logout confirmation dialog
- Clears user session and returns to LoginActivity

## Authentication Flow

### Registration Flow
1. User clicks "Register" link on login page
2. Fills out registration form with validation
3. System checks for duplicate email
4. If valid, user is registered in SharedPreferences
5. User is redirected back to login page
6. User can now login with registered credentials

### Login Flow
1. User enters email and password
2. System validates credentials against stored users
3. If valid, user session is created
4. User is redirected to MainActivity
5. User info stored in SharedPreferences for current session

### Logout Flow
1. User taps logout button in settings
2. Confirmation dialog appears
3. If confirmed, user session is cleared
4. User is redirected to LoginActivity

## Data Storage
- User data stored in SharedPreferences (SharedPreferences file: `cinetrack_auth`)
- User database stored as JSON in SharedPreferences
- No sensitive data stored unencrypted (for production, use encryption)
- Session info stored in SharedPreferences

## Security Considerations
**Note:** This implementation is for local testing purposes. For production:
- Implement proper password hashing (bcrypt, scrypt, PBKDF2)
- Encrypt stored data using Cipher
- Never store passwords in plain text
- Implement token-based authentication
- Use secure server-based backend

## Validation Features
- Email format validation using Patterns.EMAIL_ADDRESS
- Minimum password length (6 characters)
- Minimum username length (3 characters)
- Password confirmation matching
- Duplicate email prevention
- Empty field validation

## UI/UX Features
- Material Design components
- Dark mode support (uses theme attributes)
- Error message display
- Password visibility toggle
- Confirmation dialogs
- User feedback via Toast messages
- Professional branding with logo

## AndroidManifest.xml Updates
Added activities:
- LoginActivity
- RegisterActivity

## Theme Attributes Used
- colorSurface - Main background color
- colorOnSurface - Primary text color
- colorOnSurfaceVariant - Secondary text color

## Dependencies
- Gson (for JSON serialization)
- Material Design Components
- AndroidX AppCompat
- SharedPreferences (built-in)

## Files Modified/Created

### New Files:
- ✅ `model/User.java`
- ✅ `utils/AuthPreferences.java`
- ✅ `activity/LoginActivity.java`
- ✅ `activity/RegisterActivity.java`
- ✅ `layout/activity_login.xml`
- ✅ `layout/activity_register.xml`

### Modified Files:
- ✅ `activity/MainActivity.java` - Added authentication check
- ✅ `fragment/SettingsFragment.java` - Added logout functionality
- ✅ `layout/fragment_settings.xml` - Added logout button
- ✅ `AndroidManifest.xml` - Registered new activities

## Build Status
✅ BUILD SUCCESSFUL - No compilation errors

## Testing Checklist
- [ ] Register new user
- [ ] Try registering with duplicate email
- [ ] Try registering with invalid email
- [ ] Try registering with short password
- [ ] Login with registered credentials
- [ ] Login with wrong password
- [ ] Login with non-existent email
- [ ] Logout and verify redirect
- [ ] Test dark/light mode during login
- [ ] Test navigation between login and register
- [ ] Test app restart (should redirect to login if not authenticated)

