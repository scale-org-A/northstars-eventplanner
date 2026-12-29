/**
 * NorthStars Event Planner - Main Application
 * Handles UI interactions and page management
 */

const App = {
    // Current state
    currentPage: 'events',
    events: [],
    bookings: [],
    selectedEvent: null,
    currentBooking: null,

    /**
     * Initialize application
     */
    init() {
        this.setupEventListeners();
        this.updateAuthUI();
        this.loadEvents();
    },

    /**
     * Setup all event listeners
     */
    setupEventListeners() {
        // Navigation
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                const page = e.target.dataset.page;
                this.navigateTo(page);
            });
        });

        // Auth modal
        document.getElementById('close-auth-modal').addEventListener('click', () => {
            this.closeModal('auth-modal');
        });

        // Auth tabs
        document.querySelectorAll('.auth-tab').forEach(tab => {
            tab.addEventListener('click', (e) => {
                this.switchAuthTab(e.target.dataset.tab);
            });
        });

        // Login form
        document.getElementById('login-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.handleLogin();
        });

        // Register form
        document.getElementById('register-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.handleRegister();
        });

        // Event modal
        document.getElementById('close-event-modal').addEventListener('click', () => {
            this.closeModal('event-modal');
        });

        // Payment modal
        document.getElementById('close-payment-modal').addEventListener('click', () => {
            this.closeModal('payment-modal');
        });

        // Payment form
        document.getElementById('payment-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.handlePayment();
        });

        // Create event form
        document.getElementById('create-event-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.handleCreateEvent();
        });

        // Search
        document.getElementById('search-input').addEventListener('input', (e) => {
            this.filterEvents(e.target.value);
        });

        // Category filters
        document.querySelectorAll('.filter-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
                e.target.classList.add('active');
                this.filterByCategory(e.target.dataset.category);
            });
        });

        // Close modals on outside click
        document.querySelectorAll('.modal').forEach(modal => {
            modal.addEventListener('click', (e) => {
                if (e.target === modal) {
                    modal.classList.remove('active');
                }
            });
        });

        // Profile form
        document.getElementById('profile-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.handleProfileUpdate();
        });
    },

    // ==========================================
    // Navigation
    // ==========================================

    navigateTo(page) {
        // Update nav links
        document.querySelectorAll('.nav-link').forEach(link => {
            link.classList.toggle('active', link.dataset.page === page);
        });

        // Show/hide pages
        document.querySelectorAll('.page').forEach(p => {
            p.classList.remove('active');
        });
        document.getElementById(`${page}-page`).classList.add('active');

        this.currentPage = page;

        // Load page-specific data
        if (page === 'events') {
            this.loadEvents();
        } else if (page === 'my-bookings') {
            if (API.isLoggedIn()) {
                this.loadBookings();
            } else {
                this.openModal('auth-modal');
                this.showToast('Please login to view your bookings', 'info');
            }
        } else if (page === 'profile') {
            if (API.isLoggedIn()) {
                this.loadProfile();
            } else {
                this.openModal('auth-modal');
                this.showToast('Please login to view your profile', 'info');
            }
        } else if (page === 'admin') {
            if (API.isLoggedIn()) {
                this.loadAdminDashboard();
            } else {
                this.openModal('auth-modal');
                this.showToast('Please login to access admin dashboard', 'info');
            }
        }
    },

    // ==========================================
    // Authentication
    // ==========================================

    updateAuthUI() {
        const authContainer = document.getElementById('nav-auth');

        if (API.isLoggedIn()) {
            const initial = API.currentUser.username.charAt(0).toUpperCase();

            // Show/hide admin link based on role
            const adminLink = document.getElementById('nav-admin');
            if (API.currentUser.roles && (API.currentUser.roles.includes('ADMIN') || API.currentUser.roles === 'ADMIN')) {
                adminLink.style.display = 'inline-block';
            } else {
                adminLink.style.display = 'none';
            }

            authContainer.innerHTML = `
                <div class="user-info">
                    <div class="user-avatar">${initial}</div>
                    <span class="user-name">${API.currentUser.username}</span>
                </div>
                <button class="btn btn-secondary btn-sm" onclick="App.handleLogout()">Logout</button>
            `;
        } else {
            authContainer.innerHTML = `
                <button class="btn btn-secondary btn-sm" onclick="App.openModal('auth-modal')">Login</button>
                <button class="btn btn-primary btn-sm" onclick="App.openModal('auth-modal'); App.switchAuthTab('register')">Sign Up</button>
            `;
        }
    },

    switchAuthTab(tab) {
        document.querySelectorAll('.auth-tab').forEach(t => {
            t.classList.toggle('active', t.dataset.tab === tab);
        });
        document.querySelectorAll('.auth-form').forEach(f => {
            f.classList.toggle('active', f.id === `${tab}-form`);
        });
        // Clear messages
        document.getElementById('login-message').className = 'form-message';
        document.getElementById('register-message').className = 'form-message';
    },

    async handleLogin() {
        const username = document.getElementById('login-username').value;
        const password = document.getElementById('login-password').value;
        const messageEl = document.getElementById('login-message');

        try {
            await API.login(username, password);
            this.updateAuthUI();
            this.closeModal('auth-modal');
            this.showToast(`Welcome back, ${username}!`, 'success');

            // Clear form
            document.getElementById('login-form').reset();
        } catch (error) {
            messageEl.textContent = 'Invalid username or password';
            messageEl.className = 'form-message error';
        }
    },

    async handleRegister() {
        const username = document.getElementById('register-username').value;
        const email = document.getElementById('register-email').value;
        const password = document.getElementById('register-password').value;
        const messageEl = document.getElementById('register-message');

        try {
            const user = await API.register(username, email, password);

            // Auto-login after registration
            API.currentUser = user;
            API.authToken = 'demo-token-' + user.id;
            localStorage.setItem('northstars_user', JSON.stringify(user));
            localStorage.setItem('northstars_token', API.authToken);

            this.updateAuthUI();
            this.closeModal('auth-modal');
            this.showToast(`Account created! Welcome, ${username}!`, 'success');

            // Clear form
            document.getElementById('register-form').reset();
        } catch (error) {
            messageEl.textContent = error.message || 'Registration failed. Username or email may already exist.';
            messageEl.className = 'form-message error';
        }
    },

    handleLogout() {
        API.logout();
        this.updateAuthUI();
        this.navigateTo('events');
        this.showToast('You have been logged out', 'info');
    },

    // ==========================================
    // Events
    // ==========================================

    async loadEvents() {
        const grid = document.getElementById('events-grid');
        grid.innerHTML = '<div class="loading">Loading events...</div>';

        try {
            this.events = await API.getEvents();
            this.renderEvents(this.events);
        } catch (error) {
            grid.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">&#9888;</div>
                    <h3>Unable to load events</h3>
                    <p>Please make sure the backend services are running.</p>
                    <button class="btn btn-primary mt-2" onclick="App.loadEvents()">Try Again</button>
                </div>
            `;
        }
    },

    renderEvents(events) {
        const grid = document.getElementById('events-grid');

        if (!events || events.length === 0) {
            grid.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">&#128197;</div>
                    <h3>No events found</h3>
                    <p>Check back later for upcoming events!</p>
                </div>
            `;
            return;
        }

        grid.innerHTML = events.map(event => this.createEventCard(event)).join('');

        // Add click handlers
        grid.querySelectorAll('.event-card').forEach(card => {
            card.addEventListener('click', () => {
                const eventId = card.dataset.eventId;
                this.showEventDetail(eventId);
            });
        });
    },

    createEventCard(event) {
        const date = new Date(event.date);
        const formattedDate = date.toLocaleDateString('en-US', {
            weekday: 'short',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });

        const priceText = event.price > 0 ? `${event.price} TRY` : 'Free';
        const priceClass = event.price > 0 ? '' : 'free';
        const capacityClass = event.capacity < 10 ? 'low' : '';
        const statusClass = (event.status || 'published').toLowerCase();

        const categoryIcons = {
            meetup: '&#128101;',
            workshop: '&#128736;',
            conference: '&#127891;',
            concert: '&#127925;'
        };
        const icon = categoryIcons[event.category] || '&#128197;';

        return `
            <div class="event-card" data-event-id="${event.id}">
                <div class="event-image">
                    <span class="event-icon">${icon}</span>
                    <span class="event-category-badge">${event.category || 'Event'}</span>
                    <span class="event-status-badge ${statusClass}">${event.status || 'Published'}</span>
                </div>
                <div class="event-content">
                    <h3 class="event-title">${event.title}</h3>
                    <div class="event-meta">
                        <div class="event-meta-item">
                            <span class="icon">&#128197;</span>
                            <span>${formattedDate}</span>
                        </div>
                        <div class="event-meta-item">
                            <span class="icon">&#128205;</span>
                            <span>${event.location || 'TBA'}</span>
                        </div>
                    </div>
                    <div class="event-footer">
                        <span class="event-price ${priceClass}">${priceText}</span>
                        <span class="event-capacity ${capacityClass}">${event.capacity} spots left</span>
                    </div>
                </div>
            </div>
        `;
    },

    filterEvents(searchTerm) {
        const filtered = this.events.filter(event =>
            event.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
            (event.description && event.description.toLowerCase().includes(searchTerm.toLowerCase())) ||
            (event.location && event.location.toLowerCase().includes(searchTerm.toLowerCase()))
        );
        this.renderEvents(filtered);
    },

    filterByCategory(category) {
        if (category === 'all') {
            this.renderEvents(this.events);
        } else {
            const filtered = this.events.filter(event =>
                event.category && event.category.toLowerCase() === category.toLowerCase()
            );
            this.renderEvents(filtered);
        }
    },

    async showEventDetail(eventId) {
        try {
            const event = await API.getEventById(eventId);
            this.selectedEvent = event;

            const date = new Date(event.date);
            const formattedDate = date.toLocaleDateString('en-US', {
                weekday: 'long',
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            });
            const formattedTime = date.toLocaleTimeString('en-US', {
                hour: '2-digit',
                minute: '2-digit'
            });

            const priceText = event.price > 0 ? `${event.price} TRY` : 'Free';
            const priceClass = event.price > 0 ? '' : 'free';

            const content = document.getElementById('event-detail-content');
            content.innerHTML = `
                <div class="event-detail">
                    <div class="event-detail-header">
                        <h2 class="event-detail-title">${event.title}</h2>
                        <span class="event-detail-category">${event.category || 'Event'}</span>
                    </div>

                    <p class="event-detail-description">${event.description || 'No description available.'}</p>

                    <div class="event-detail-info">
                        <div class="info-item">
                            <span class="info-icon">&#128197;</span>
                            <div>
                                <span class="info-label">Date</span>
                                <span class="info-value">${formattedDate}</span>
                            </div>
                        </div>
                        <div class="info-item">
                            <span class="info-icon">&#128336;</span>
                            <div>
                                <span class="info-label">Time</span>
                                <span class="info-value">${formattedTime}</span>
                            </div>
                        </div>
                        <div class="info-item">
                            <span class="info-icon">&#128205;</span>
                            <div>
                                <span class="info-label">Location</span>
                                <span class="info-value">${event.location || 'TBA'}</span>
                            </div>
                        </div>
                        <div class="info-item">
                            <span class="info-icon">&#128101;</span>
                            <div>
                                <span class="info-label">Available Spots</span>
                                <span class="info-value">${event.capacity}</span>
                            </div>
                        </div>
                    </div>

                    <div class="event-detail-footer">
                        <span class="detail-price ${priceClass}">${priceText}</span>
                        <button class="btn btn-primary" onclick="App.handleBookEvent('${event.id}')">
                            Book Now
                        </button>
                    </div>
                </div>
            `;

            this.openModal('event-modal');
        } catch (error) {
            this.showToast('Failed to load event details', 'error');
        }
    },

    // ==========================================
    // Bookings
    // ==========================================

    async handleBookEvent(eventId) {
        if (!API.isLoggedIn()) {
            this.closeModal('event-modal');
            this.openModal('auth-modal');
            this.showToast('Please login to book an event', 'info');
            return;
        }

        try {
            const booking = await API.createBooking(eventId, API.currentUser.id);
            this.currentBooking = booking;

            // Close event modal
            this.closeModal('event-modal');

            // Show payment modal if event has a price
            if (this.selectedEvent && this.selectedEvent.price > 0) {
                this.showPaymentModal(booking, this.selectedEvent);
            } else {
                // Free event - auto confirm
                await API.confirmBooking(booking.id);
                this.showToast('Booking confirmed!', 'success');
                this.loadBookings();
            }
        } catch (error) {
            this.showToast('Failed to create booking. Please try again.', 'error');
        }
    },

    showPaymentModal(booking, event) {
        const details = document.getElementById('payment-details');
        details.innerHTML = `
            <p><span>Event:</span> <span>${event.title}</span></p>
            <p><span>Booking ID:</span> <span>${booking.id.substring(0, 8)}...</span></p>
            <p><span>Amount:</span> <span class="amount">${event.price} TRY</span></p>
        `;
        this.openModal('payment-modal');
    },

    async handlePayment() {
        const messageEl = document.getElementById('payment-message');

        try {
            // Create payment
            const payment = await API.createPayment(
                this.currentBooking.id,
                this.selectedEvent.price,
                'TRY'
            );

            // Payment succeeded (stub returns SUCCEEDED)
            if (payment.status === 'SUCCEEDED') {
                // Confirm booking
                await API.confirmBooking(this.currentBooking.id);

                this.closeModal('payment-modal');
                this.showToast('Payment successful! Booking confirmed.', 'success');

                // Reload events to update capacity
                this.loadEvents();
            } else {
                messageEl.textContent = 'Payment is being processed...';
                messageEl.className = 'form-message info';
            }
        } catch (error) {
            messageEl.textContent = 'Payment failed. Please try again.';
            messageEl.className = 'form-message error';
        }
    },

    async loadBookings() {
        const container = document.getElementById('bookings-container');
        container.innerHTML = '<div class="loading">Loading bookings...</div>';

        if (!API.isLoggedIn()) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">&#128274;</div>
                    <h3>Please login</h3>
                    <p>You need to be logged in to view your bookings.</p>
                    <button class="btn btn-primary mt-2" onclick="App.openModal('auth-modal')">Login</button>
                </div>
            `;
            return;
        }

        try {
            this.bookings = await API.getMyBookings();
            this.renderBookings(this.bookings);
        } catch (error) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">&#9888;</div>
                    <h3>Unable to load bookings</h3>
                    <p>Please make sure the backend services are running.</p>
                    <button class="btn btn-primary mt-2" onclick="App.loadBookings()">Try Again</button>
                </div>
            `;
        }
    },

    renderBookings(bookings) {
        const container = document.getElementById('bookings-container');

        if (!bookings || bookings.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon">&#128203;</div>
                    <h3>No bookings yet</h3>
                    <p>Browse events and make your first booking!</p>
                    <button class="btn btn-primary mt-2" onclick="App.navigateTo('events')">Browse Events</button>
                </div>
            `;
            return;
        }

        container.innerHTML = bookings.map(booking => this.createBookingCard(booking)).join('');
    },

    createBookingCard(booking) {
        const date = new Date(booking.createdAt);
        const formattedDate = date.toLocaleDateString('en-US', {
            month: 'short',
            day: 'numeric',
            year: 'numeric'
        });

        const statusClass = booking.status.toLowerCase();

        const categoryIcons = {
            meetup: '&#128101;',
            workshop: '&#128736;',
            conference: '&#127891;',
            concert: '&#127925;'
        };

        const showCancel = booking.status === 'PENDING' || booking.status === 'CONFIRMED';
        const showPay = booking.status === 'PENDING';

        return `
            <div class="booking-card" data-booking-id="${booking.id}">
                <div class="booking-image">
                    <span class="event-icon">&#128197;</span>
                </div>
                <div class="booking-content">
                    <div class="booking-header">
                        <h3 class="booking-title">Event: ${booking.eventId}</h3>
                        <span class="booking-status ${statusClass}">${booking.status}</span>
                    </div>
                    <div class="booking-details">
                        <span>&#128197; Booked on ${formattedDate}</span>
                        <span>&#128279; ID: ${booking.id.substring(0, 8)}...</span>
                    </div>
                    <div class="booking-actions">
                        ${showPay ? `<button class="btn btn-primary btn-sm" onclick="App.payForBooking('${booking.id}')">Pay Now</button>` : ''}
                        ${showCancel ? `<button class="btn btn-danger btn-sm" onclick="App.cancelBooking('${booking.id}')">Cancel</button>` : ''}
                    </div>
                </div>
            </div>
        `;
    },

    async payForBooking(bookingId) {
        try {
            const booking = await API.getBookingById(bookingId);
            this.currentBooking = booking;

            // Try to get event for price
            try {
                this.selectedEvent = await API.getEventById(booking.eventId);
                this.showPaymentModal(booking, this.selectedEvent);
            } catch (e) {
                // If event not found, use default price
                this.selectedEvent = { title: 'Event', price: 100 };
                this.showPaymentModal(booking, this.selectedEvent);
            }
        } catch (error) {
            this.showToast('Failed to load booking details', 'error');
        }
    },

    async cancelBooking(bookingId) {
        if (!confirm('Are you sure you want to cancel this booking?')) {
            return;
        }

        try {
            await API.cancelBooking(bookingId);
            this.showToast('Booking cancelled successfully', 'success');
            this.loadBookings();
        } catch (error) {
            this.showToast('Failed to cancel booking', 'error');
        }
    },

    // ==========================================
    // Create Event (for organizers)
    // ==========================================

    async handleCreateEvent() {
        if (!API.isLoggedIn()) {
            this.showToast('Please login to create an event', 'info');
            return;
        }

        const messageEl = document.getElementById('create-event-message');

        const eventData = {
            title: document.getElementById('event-title').value,
            description: document.getElementById('event-description').value,
            category: document.getElementById('event-category').value,
            capacity: parseInt(document.getElementById('event-capacity').value),
            date: document.getElementById('event-date').value,
            price: parseFloat(document.getElementById('event-price').value),
            location: document.getElementById('event-location').value,
            organizerId: API.currentUser.id,
            status: 'PUBLISHED'
        };

        try {
            await API.createEvent(eventData);
            messageEl.textContent = 'Event created successfully!';
            messageEl.className = 'form-message success';

            document.getElementById('create-event-form').reset();

            // Reload events
            this.loadEvents();

            setTimeout(() => {
                this.navigateTo('events');
            }, 1500);
        } catch (error) {
            messageEl.textContent = 'Failed to create event. Please try again.';
            messageEl.className = 'form-message error';
        }
    },

    // ==========================================
    // Modal Helpers
    // ==========================================

    openModal(modalId) {
        document.getElementById(modalId).classList.add('active');
    },

    closeModal(modalId) {
        document.getElementById(modalId).classList.remove('active');
    },

    // ==========================================
    // Toast Notifications
    // ==========================================

    showToast(message, type = 'info') {
        const container = document.getElementById('toast-container');

        const icons = {
            success: '&#10004;',
            error: '&#10006;',
            info: '&#8505;'
        };

        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.innerHTML = `
            <span class="toast-icon">${icons[type]}</span>
            <span>${message}</span>
        `;

        container.appendChild(toast);

        // Auto remove after 4 seconds
        setTimeout(() => {
            toast.style.animation = 'slideIn 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    },

    // ==========================================
    // Profile Management
    // ==========================================

    loadProfile() {
        if (!API.currentUser) return;

        document.getElementById('profile-username').value = API.currentUser.username;
        document.getElementById('profile-email').value = API.currentUser.email || '';
        document.getElementById('current-password').value = '';
        document.getElementById('new-password').value = '';

        const messageEl = document.getElementById('profile-message');
        messageEl.textContent = '';
    },

    async handleProfileUpdate() {
        const email = document.getElementById('profile-email').value;
        const currentPassword = document.getElementById('current-password').value;
        const newPassword = document.getElementById('new-password').value;
        const messageEl = document.getElementById('profile-message');

        try {
            const profileData = {};

            if (email && email !== API.currentUser.email) {
                profileData.email = email;
            }

            if (currentPassword && newPassword) {
                if (newPassword.length < 8) {
                    messageEl.textContent = 'New password must be at least 8 characters';
                    messageEl.className = 'form-message error';
                    return;
                }
                profileData.currentPassword = currentPassword;
                profileData.newPassword = newPassword;
            }

            if (Object.keys(profileData).length === 0) {
                messageEl.textContent = 'No changes to save';
                messageEl.className = 'form-message error';
                return;
            }

            const updatedUser = await API.updateProfile(API.currentUser.id, profileData);

            // Update local user data
            API.currentUser = updatedUser;
            localStorage.setItem('northstars_user', JSON.stringify(updatedUser));

            messageEl.textContent = 'Profile updated successfully!';
            messageEl.className = 'form-message success';

            // Clear password fields
            document.getElementById('current-password').value = '';
            document.getElementById('new-password').value = '';

            this.showToast('Profile updated successfully!', 'success');
        } catch (error) {
            messageEl.textContent = error.message || 'Failed to update profile';
            messageEl.className = 'form-message error';
        }
    },

    // ==========================================
    // Admin Dashboard
    // ==========================================

    async loadAdminDashboard() {
        try {
            // Load statistics
            const stats = await API.getAdminStats();

            document.getElementById('stat-users').textContent = stats.users || 0;
            document.getElementById('stat-events').textContent = stats.events || 0;
            document.getElementById('stat-bookings').textContent = stats.bookings || 0;
            document.getElementById('stat-confirmed').textContent = stats.confirmedBookings || 0;

            // Load all users
            const users = await API.getAllUsers();
            this.renderAdminUsers(users);
        } catch (error) {
            console.error('Failed to load admin dashboard:', error);
            this.showToast('Failed to load admin dashboard', 'error');
        }
    },

    renderAdminUsers(users) {
        const tbody = document.getElementById('admin-users-tbody');

        if (!users || users.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4">No users found</td></tr>';
            return;
        }

        tbody.innerHTML = users.map(user => `
            <tr>
                <td>${user.username}</td>
                <td>${user.email}</td>
                <td><span class="badge">${user.roles || 'USER'}</span></td>
                <td>${new Date(user.createdAt).toLocaleDateString()}</td>
            </tr>
        `).join('');
    }
};

// Initialize app when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    App.init();
});
