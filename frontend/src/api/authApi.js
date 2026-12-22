import api from './api'

export async function register(email, displayName, password) {
    const response = await api.post('/auth/register', {
        email,
        displayName,
        password
    })

    return response.data
}

export async function login(email, password) {
    const credentials = new URLSearchParams()

    credentials.append('email', email)
    credentials.append('password', password)

    await api.post('/auth/login', credentials, {
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    })
}

export async function logout() {
    await api.post('/auth/logout')
}

export async function getCurrentUser() {
    const response = await api.get('/auth/me')

    return response.data
}