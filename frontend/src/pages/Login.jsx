import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import useAuth from '../context/useAuth'

export default function Login() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function handleSubmit(event) {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
            await login(email, password)

            navigate('/', { replace: true })
        } catch (exception) {
            if (exception.response?.status === 401) {
                setError('Invalid email address or password.')
            } else {
                setError('Unable to log in. Please try again.')
            }
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-container">

            <div className="card auth-card shadow-sm">
                <div className="card-body p-4">

                    <h2 className="mb-2">Welcome back</h2>

                    <p className="text-secondary mb-4">
                        Log in to PremierPredict.
                    </p>

                    {location.state?.message && (
                        <div className="alert alert-success" role="status">
                            {location.state.message}
                        </div>
                    )}

                    {error && (
                        <div className="alert alert-danger" role="alert">
                            {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>

                        <div className="mb-3">
                            <label htmlFor="email" className="form-label">
                                Email address
                            </label>

                            <input
                                id="email"
                                type="email"
                                className="form-control"
                                value={email}
                                onChange={event => setEmail(event.target.value)}
                                autoComplete="email"
                                required
                            />
                        </div>

                        <div className="mb-4">
                            <label htmlFor="password" className="form-label">
                                Password
                            </label>

                            <input
                                id="password"
                                type="password"
                                className="form-control"
                                value={password}
                                onChange={event => setPassword(event.target.value)}
                                autoComplete="current-password"
                                required
                            />
                        </div>

                        <button
                            className="btn btn-premier w-100"
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? 'Logging in...' : 'Login'}
                        </button>

                    </form>

                    <p className="text-center mt-4 mb-0">
                        Don't have an account? <Link to="/register">Register</Link>
                    </p>

                </div>
            </div>

        </div>
    )
}