import useAuth from '../context/useAuth'
import { Link } from 'react-router-dom'

export default function Dashboard() {
    const { user } = useAuth()

    return (
        <div className="container py-4">

            <div className="dashboard-banner p-4 mb-4 rounded">
                <h1>Welcome, {user.displayName}</h1>

                <p className="mb-0">
                    Your Premier League prediction competition.
                </p>
            </div>

            {user?.role === 'ADMIN' && (
                <div className="card p-4 mb-4">
                    <h4>League Administration</h4>
                    <p>
                        Manage participant accounts and synchronise
                        Premier League data.
                    </p>
                    <div>
                        <Link to="/admin" className="btn btn-premier">
                            Manage League
                        </Link>
                    </div>
                </div>
            )}

            {user.membershipStatus === 'PENDING' && (
                <div className="alert alert-warning">
                    Your account is awaiting administrator approval.
                </div>
            )}

            {user.membershipStatus === 'INACTIVE' && (
                <div className="alert alert-secondary">
                    Your league membership is currently inactive.
                </div>
            )}

            <div className="row g-3">

                <div className="col-md-4">
                    <div className="card h-100 shadow-sm">
                        <div className="card-body">
                            <h5>Membership</h5>
                            <p className="fs-4 mb-0">
                                {user.membershipStatus}
                            </p>
                        </div>
                    </div>
                </div>

                <div className="col-md-4">
                    <div className="card h-100 shadow-sm">
                        <div className="card-body">
                            <h5>Account role</h5>
                            <p className="fs-4 mb-0">
                                {user.role}
                            </p>
                        </div>
                    </div>
                </div>

                <div className="col-md-4">
                    <div className="card h-100 shadow-sm">
                        <div className="card-body">
                            <h5>Competition points</h5>
                            <p className="fs-4 mb-0">—</p>
                        </div>
                    </div>
                </div>

            </div>

            <div className="card shadow-sm mt-4">
                <div className="card-body">

                    <h4>Premier League Fixtures</h4>

                    <p className="text-secondary">
                        Browse upcoming matches, kickoff times
                        and previous gameweek results.
                    </p>

                    <Link className="btn btn-premier" to="/fixtures">
                        View fixtures
                    </Link>

                </div>
            </div>

        </div>
    )
}