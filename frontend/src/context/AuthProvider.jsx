import { useState, useEffect } from 'react'
import AuthContext from './AuthContext'
import * as authApi from '../api/authApi'

export default function AuthProvider({ children }) {
    const [user, setUser] = useState(null)
    const [loading, setLoading] = useState(true)

    // Restore authentication when the page is refreshed.
    useEffect(() => {
        authApi.getCurrentUser()
            .then(setUser)
            .catch(() => setUser(null))
            .finally(() => setLoading(false))
    }, [])

    async function login(email, password) {
        await authApi.login(email, password)

        const currentUser = await authApi.getCurrentUser()

        setUser(currentUser)
    }

    async function logout() {
        await authApi.logout()

        setUser(null)
    }

    return (
        <AuthContext.Provider value={{
            user,
            loading,
            login,
            logout
        }}>
            {children}
        </AuthContext.Provider>
    )
}