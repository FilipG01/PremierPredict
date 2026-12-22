import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/authApi'

export default function Register() {
    const navigate = useNavigate()

    const [displayName, setDisplayName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function handleSubmit(event) {
        event.preventDefault()
        setError('')

        if (password !== confirmPassword) {
            setError('Passwords do not match.')
            return
        }

        if (new TextEncoder().encode(password).length > 72) {
            setError('Password must not exceed 72 bytes.')
            return
        }

        setLoading(true)

        try {
            await register(email, displayName, password)

            navigate('/login', {
                state: {
                    message: 'Account created successfully. You can now log in.'
                }
            })
        } catch (exception) {
            const data = exception.response?.data

            if (data && typeof data === 'object') {
                setError(
                    data.message || Object.values(data).join(' ')
                )
            } else {
                setError('Registration failed. Please try again.')
            }
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-container">

            <div className="card auth-card shadow-sm">
                <div className="card-body p-4">

                    <h2 className="mb-2">Create an account</h2>

                    <p className="text-secondary mb-4">
                        Join the PremierPredict competition.
                    </p>

                    {error && (
                        <div className="alert alert-danger" role="alert">
                            {error}
                        </div>
                    )}

                    <form onSubmit={handleSubmit}>

                        <div className="mb-3">
                            <label htmlFor="displayName" className="form-label">
                                Display name
                            </label>

                            <input
                                id="displayName"
                                className="form-control"
                                value={displayName}
                                onChange={event => setDisplayName(event.target.value)}
                                minLength={2}
                                maxLength={50}
                                autoComplete="nickname"
                                required
                            />
                        </div>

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
                                maxLength={255}
                                autoComplete="email"
                                required
                            />
                        </div>

                        <div className="mb-3">
                            <label htmlFor="password" className="form-label">
                                Password
                            </label>

                            <input
                                id="password"
                                type="password"
                                className="form-control"
                                value={password}
                                onChange={event => setPassword(event.target.value)}
                                minLength={12}
                                maxLength={72}
                                autoComplete="new-password"
                                required
                            />

                            <div className="form-text">
                                Use at least 12 characters.
                            </div>
                        </div>

                        <div className="mb-4">
                            <label htmlFor="confirmPassword" className="form-label">
                                Confirm password
                            </label>

                            <input
                                id="confirmPassword"
                                type="password"
                                className="form-control"
                                value={confirmPassword}
                                onChange={event => setConfirmPassword(event.target.value)}
                                autoComplete="new-password"
                                required
                            />
                        </div>

                        <button
                            className="btn btn-premier w-100"
                            type="submit"
                            disabled={loading}
                        >
                            {loading ? 'Creating account...' : 'Register'}
                        </button>

                    </form>

                    <p className="text-center mt-4 mb-0">
                        Already registered? <Link to="/login">Login</Link>
                    </p>

                </div>
            </div>

        </div>
    )
}