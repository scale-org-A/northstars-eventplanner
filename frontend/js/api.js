/**
 * NorthStars Event Planner - API Module
 * Handles all communication with backend services through the API Gateway
 */

const API = {
    // Base URL for API Gateway
    BASE_URL: 'http://localhost:8080',

    // Current user data
    currentUser: null,
    authToken: null,

    /**
     * Initialize API module - load saved auth data
     */
    init() {
        const savedUser = localStorage.getItem('northstars_user');
        const savedToken = localStorage.getItem('northstars_token');
        if (savedUser && savedToken) {
            this.currentUser = JSON.parse(savedUser);
            this.authToken = savedToken;
        }
    },

    /**
     * Make HTTP request to API
     */
    async request(endpoint, options = {}) {
        const url = `${this.BASE_URL}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        if (this.authToken) {
            headers['Authorization'] = `Bearer ${this.authToken}`;
        }

        try {
            const response = await fetch(url, {
                ...options,
                headers
            });

            // Handle non-JSON responses
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                const data = await response.json();
                if (!response.ok) {
                    throw new Error(data.message || `HTTP error ${response.status}`);
                }
                return data;
            } else {
                if (!response.ok) {
                    throw new Error(`HTTP error ${response.status}`);
                }
                return await response.text();
            }
        } catch (error) {
            console.error(`API Error (${endpoint}):`, error);
            throw error;
        }
    },

    // ==========================================
    // User Service APIs
    // ==========================================

    /**
     * Register new user
     */
    async register(username, email, password) {
        const data = await this.request('/users/register', {
            method: 'POST',
            body: JSON.stringify({ username, email, password })
        });
        return data;
    },

    /**
     * Login user
     */
    async login(username, password) {
        const data = await this.request('/users/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });

        // Save auth data
        this.authToken = data.token;
        localStorage.setItem('northstars_token', data.token);

        // Get user profile (using token to extract user ID)
        // For demo, we'll fetch by username
        const users = await this.getUserByUsername(username);
        this.currentUser = users;
        localStorage.setItem('northstars_user', JSON.stringify(users));

        return data;
    },

    /**
     * Logout user
     */
    logout() {
        this.currentUser = null;
        this.authToken = null;
        localStorage.removeItem('northstars_user');
        localStorage.removeItem('northstars_token');
    },

    /**
     * Get user by ID
     */
    async getUserById(userId) {
        return await this.request(`/users/${userId}`);
    },

    /**
     * Get user by username (using /users/me with query param for demo)
     */
    async getUserByUsername(username) {
        // For demo, we'll use the user data from registration/login response
        // In production, this would use JWT token validation
        return this.currentUser;
    },

    /**
     * Check if user is logged in
     */
    isLoggedIn() {
        return this.currentUser !== null && this.authToken !== null;
    },

    /**
     * Update user profile
     */
    async updateProfile(userId, profileData) {
        return await this.request(`/users/${userId}`, {
            method: 'PUT',
            body: JSON.stringify(profileData)
        });
    },

    /**
     * Get all users (Admin only)
     */
    async getAllUsers() {
        return await this.request('/users');
    },

    // ==========================================
    // Event Catalog Service APIs
    // ==========================================

    /**
     * Get all events
     */
    async getEvents() {
        return await this.request('/events');
    },

    /**
     * Get event by ID
     */
    async getEventById(eventId) {
        return await this.request(`/events/${eventId}`);
    },

    /**
     * Create new event (for organizers)
     */
    async createEvent(eventData) {
        return await this.request('/events', {
            method: 'POST',
            body: JSON.stringify(eventData)
        });
    },

    /**
     * Update event
     */
    async updateEvent(eventId, eventData) {
        return await this.request(`/events/${eventId}`, {
            method: 'PUT',
            body: JSON.stringify(eventData)
        });
    },

    /**
     * Publish event
     */
    async publishEvent(eventId) {
        return await this.request(`/events/${eventId}/publish`, {
            method: 'POST'
        });
    },

    /**
     * Delete event
     */
    async deleteEvent(eventId) {
        return await this.request(`/events/${eventId}`, {
            method: 'DELETE'
        });
    },

    // ==========================================
    // Booking Service APIs
    // ==========================================

    /**
     * Create new booking
     */
    async createBooking(eventId, userId) {
        return await this.request('/bookings', {
            method: 'POST',
            body: JSON.stringify({ eventId, userId })
        });
    },

    /**
     * Get booking by ID
     */
    async getBookingById(bookingId) {
        return await this.request(`/bookings/${bookingId}`);
    },

    /**
     * Get bookings for current user
     */
    async getMyBookings() {
        if (!this.currentUser) {
            throw new Error('User not logged in');
        }
        return await this.request(`/bookings?userId=${this.currentUser.id}`);
    },

    /**
     * Confirm booking
     */
    async confirmBooking(bookingId) {
        return await this.request(`/bookings/${bookingId}/confirm`, {
            method: 'POST'
        });
    },

    /**
     * Cancel booking
     */
    async cancelBooking(bookingId) {
        return await this.request(`/bookings/${bookingId}/cancel`, {
            method: 'POST'
        });
    },

    // ==========================================
    // Payment Service APIs
    // ==========================================

    /**
     * Create payment
     */
    async createPayment(bookingId, amount, currency = 'TRY') {
        return await this.request('/payments', {
            method: 'POST',
            body: JSON.stringify({ bookingId, amount, currency })
        });
    },

    /**
     * Get payment by ID
     */
    async getPaymentById(paymentId) {
        return await this.request(`/payments/${paymentId}`);
    },

    /**
     * Get payment by booking ID
     */
    async getPaymentByBookingId(bookingId) {
        return await this.request(`/payments/booking/${bookingId}`);
    },

    /**
     * Request refund
     */
    async refundPayment(paymentId) {
        return await this.request(`/payments/${paymentId}/refund`, {
            method: 'POST'
        });
    },

    // ==========================================
    // Health Check APIs
    // ==========================================

    /**
     * Check service health
     */
    async checkHealth() {
        const services = ['users', 'events', 'bookings', 'payments'];
        const results = {};

        for (const service of services) {
            try {
                await this.request(`/${service}/ping`);
                results[service] = 'ok';
            } catch (error) {
                results[service] = 'error';
            }
        }

        return results;
    },

    // ==========================================
    // Admin Service APIs
    // ==========================================

    /**
     * Get admin statistics
     */
    async getAdminStats() {
        const [userStats, eventStats, bookingStats] = await Promise.all([
            this.request('/users/admin/stats'),
            this.request('/api/events/admin/stats'),
            this.request('/bookings/admin/stats')
        ]);

        return {
            users: userStats.totalUsers,
            events: eventStats.totalEvents,
            publishedEvents: eventStats.publishedEvents,
            bookings: bookingStats.totalBookings,
            confirmedBookings: bookingStats.confirmedBookings
        };
    }
};

// Initialize API on load
API.init();
