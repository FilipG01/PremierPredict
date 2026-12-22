import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    withCredentials: true
})

// Obtain a CSRF token before sending state-changing requests.
api.interceptors.request.use(async (config) => {
    const method = config.method?.toUpperCase()

    if (['POST', 'PUT', 'PATCH', 'DELETE'].includes(method)) {
        const response = await axios.get('/api/auth/csrf', {
            withCredentials: true
        })

        config.headers[response.data.headerName] = response.data.token
    }

    return config
})

export default api