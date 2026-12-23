import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import useAuth from '../context/useAuth'

export default function Navbar() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()
    const [error, setError] = useState('')

    async function handleLogout() {
        try {
            await logout()
            setError('')
            navigate('/login')
        } catch {
            setError('Unable to log out. Please try again.')
        }
    }

    return (
        <nav className="navbar navbar-dark premier-navbar">
            <div className="container d-flex flex-wrap gap-3">

                <Link className="navbar-brand fw-bold" to="/">
                    PremierPredict
                </Link>

                <div className="d-flex align-items-center gap-3">

                    {user ? (
                        <>
                            <Link className="nav-link text-white" to="/">
                                Dashboard
                            </Link>

                            <Link className="nav-link text-white" to="/fixtures">
                                Fixtures
                            </Link>

                            <Link className="nav-link" to="/standings">
                                Standings
                            </Link>

                            <Link className="nav-link text-white" to="/results">
                                Results
                            </Link>

                            {user?.role === 'ADMIN' && (

                                <Link className="nav-link text-white" to="/admin">
                                    Administration
                                </Link>

                            )}

                            <span className="text-white">
                                {user.displayName}
                            </span>

                            <button
                                className="btn btn-outline-light btn-sm"
                                onClick={handleLogout}
                            >
                                Logout
                            </button>
                        </>
                    ) : (
                        <>
                            <Link
                                className="nav-link text-white"
                                to="/login"
                            >
                                Login
                            </Link>

                            <Link
                                className="btn btn-light btn-sm"
                                to="/register"
                            >
                                Register
                            </Link>
                        </>
                    )}

                </div>

                {error && (
                    <div className="text-white w-100" role="alert">
                        {error}
                    </div>
                )}

            </div>
        </nav>
    )
}