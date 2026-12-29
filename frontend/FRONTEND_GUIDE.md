# NorthStars Event Planner - Frontend Guide

## Overview
Modern, responsive web application for the NorthStars Event Planner platform. Built with vanilla JavaScript, HTML5, and CSS3.

## Features Implemented

### 🔐 Authentication
- ✅ User Registration with validation
- ✅ User Login with JWT token management
- ✅ Logout functionality
- ✅ Persistent sessions (localStorage)
- ✅ Protected routes

### 🎫 Event Management
- ✅ Browse all events
- ✅ Search events by title, description, location
- ✅ Filter events by category (Meetup, Workshop, Conference, Concert)
- ✅ View event details (capacity, price, date, location)
- ✅ Create new events (for organizers)
- ✅ Real-time capacity updates

### 📅 Booking System
- ✅ Create bookings for events
- ✅ View my bookings
- ✅ Booking status tracking (PENDING, CONFIRMED, CANCELLED)
- ✅ Cancel bookings
- ✅ Pay for pending bookings

### 💳 Payment Integration
- ✅ Secure payment modal
- ✅ Stub payment provider integration
- ✅ Automatic booking confirmation after payment
- ✅ Payment status tracking
- ✅ Free event handling (auto-confirm)

### 🎨 UI/UX Features
- ✅ Modern card-based design
- ✅ Modal dialogs for auth, events, payments
- ✅ Toast notifications
- ✅ Loading states
- ✅ Empty states with helpful messages
- ✅ Responsive layout
- ✅ Smooth animations

## Project Structure

```
frontend/
├── index.html          # Main HTML file
├── css/
│   └── style.css      # All styles
├── js/
│   ├── api.js         # API communication layer
│   └── app.js         # Application logic & UI
└── FRONTEND_GUIDE.md  # This file
```

## API Integration

### Base URL
```javascript
const API_GATEWAY = 'http://localhost:8080';
```

### Services Connected
1. **User Service** (`/users/*`)
   - POST /users/register
   - POST /users/login
   - GET /users/{id}

2. **Event Catalog Service** (`/events/*`)
   - GET /events
   - GET /events/{id}
   - POST /events
   - PUT /events/{id}
   - DELETE /events/{id}
   - POST /events/{id}/publish

3. **Booking Service** (`/bookings/*`)
   - POST /bookings
   - GET /bookings/{id}
   - GET /bookings?userId={userId}
   - POST /bookings/{id}/confirm
   - POST /bookings/{id}/cancel

4. **Payment Service** (`/payments/*`)
   - POST /payments
   - GET /payments/{id}
   - GET /payments/booking/{bookingId}
   - POST /payments/{id}/refund

## How to Run

### Prerequisites
- Backend services running (see main README.md)
- API Gateway running on port 8080

### Start Frontend
```bash
# Option 1: Using Python
cd frontend
python3 -m http.server 3000

# Option 2: Using Node.js
npx http-server -p 3000

# Option 3: Using PHP
php -S localhost:3000
```

### Access Application
Open browser and navigate to:
```
http://localhost:3000
```

## User Flows

### 1. New User Registration
1. Click "Sign Up" button
2. Fill in username, email, password
3. Click "Register"
4. Auto-login and redirect to events page

### 2. Booking an Event
1. Browse events or use search/filter
2. Click on event card to view details
3. Click "Book Now"
4. If logged in: Create booking
5. If event has price: Show payment modal
6. Complete payment
7. Booking automatically confirmed
8. Event capacity decremented

### 3. Managing Bookings
1. Go to "My Bookings" page
2. View all your bookings with status
3. Actions:
   - Pay for PENDING bookings
   - Cancel PENDING/CONFIRMED bookings
4. Status updates in real-time

### 4. Creating Events (Organizers)
1. Login as user
2. Navigate to create event page
3. Fill in event details:
   - Title
   - Description
   - Category
   - Capacity
   - Date & Time
   - Price
   - Location
4. Submit form
5. Event published automatically

## Environment Configuration

Update API base URL in `js/api.js`:

```javascript
const API = {
    BASE_URL: 'http://localhost:8080', // Change for production
    // ...
};
```

### Production Deployment
For deployment to Render or other platforms:

```javascript
const API = {
    BASE_URL: 'https://your-gateway.onrender.com',
    // ...
};
```

## Features Not Yet Implemented

### High Priority
- [ ] User profile page with edit functionality
- [ ] Admin dashboard for platform management
- [ ] Payment history page
- [ ] Event image upload
- [ ] Email notifications
- [ ] Event categories management

### Medium Priority
- [ ] Advanced search with date range
- [ ] Event recommendations
- [ ] User reviews and ratings
- [ ] Event calendar view
- [ ] Export bookings as PDF/CSV
- [ ] Dark mode

### Low Priority
- [ ] Social sharing
- [ ] Event reminders
- [ ] Waitlist for sold-out events
- [ ] Multiple currency support
- [ ] Internationalization (i18n)

## Known Limitations

1. **Authentication**: Basic JWT token storage in localStorage (vulnerable to XSS)
   - Solution: Use httpOnly cookies in production

2. **Payment**: Stub provider only (always succeeds)
   - Solution: Integrate Stripe/PayPal for production

3. **Real-time Updates**: Manual refresh required
   - Solution: Add WebSocket support for live updates

4. **No Image Upload**: Events don't support image uploads
   - Solution: Add file upload to cloud storage (AWS S3, Cloudinary)

5. **Limited Error Handling**: Some edge cases not covered
   - Solution: Add comprehensive error boundaries

## Browser Support

- ✅ Chrome 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ Edge 90+

## Security Considerations

### Implemented
- JWT token authentication
- CORS configuration
- Input validation on frontend

### To Implement (Production)
- [ ] HTTPS only
- [ ] Content Security Policy (CSP)
- [ ] XSS protection
- [ ] CSRF tokens
- [ ] Rate limiting
- [ ] SQL injection prevention (backend)

## Performance Optimizations

### Current
- Minimal dependencies (vanilla JS)
- CSS animations for smooth UX
- Lazy loading for modals

### Recommended
- Image optimization
- Code splitting
- Service Workers for offline support
- CDN for static assets

## Testing

### Manual Testing Checklist
- [ ] User can register
- [ ] User can login
- [ ] User can logout
- [ ] Events load correctly
- [ ] Search works
- [ ] Category filter works
- [ ] Event detail modal shows correct info
- [ ] Booking creation works
- [ ] Payment flow completes
- [ ] Booking confirmation works
- [ ] Booking cancellation works
- [ ] Event creation works (organizers)
- [ ] Capacity updates after booking
- [ ] Toast notifications appear
- [ ] Responsive on mobile
- [ ] Works on different browsers

### Automated Testing
Currently not implemented. Recommended tools:
- Jest for unit tests
- Cypress for E2E tests
- Selenium for browser testing

## Troubleshooting

### Issue: "Unable to load events"
**Cause**: Backend services not running or wrong API_GATEWAY URL
**Solution**:
1. Check backend is running: `./start-app.sh`
2. Verify API_GATEWAY URL in `js/api.js`
3. Check browser console for CORS errors

### Issue: "Login failed"
**Cause**: Wrong credentials or user service down
**Solution**:
1. Check user service health: `curl http://localhost:8080/users/ping`
2. Verify username/password
3. Check browser console for errors

### Issue: "Payment not processing"
**Cause**: Payment service down or booking service callback failed
**Solution**:
1. Check both services: `curl http://localhost:8080/payments/ping`
2. Check backend logs for async callback errors
3. Verify booking status in database

### Issue: "Bookings not showing"
**Cause**: Not logged in or booking service error
**Solution**:
1. Ensure user is logged in
2. Check localStorage for auth token
3. Verify booking service: `curl http://localhost:8080/bookings/ping`

## Contributing

### Code Style
- Use consistent indentation (4 spaces)
- Add comments for complex logic
- Follow existing naming conventions
- Keep functions small and focused

### Adding New Features
1. Update API layer in `js/api.js` if needed
2. Add UI logic in `js/app.js`
3. Add styles in `css/style.css`
4. Update this guide

## Contact & Support

For issues or questions:
- Check backend logs
- Review browser console errors
- Refer to main project README.md
- Contact: COMP301 NorthStars Team

---

**Last Updated**: December 2025
**Version**: 0.1.0-SNAPSHOT
