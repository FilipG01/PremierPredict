import { useState, useEffect } from 'react'
import { getCurrentGameweek, getFixtures } from '../api/fixtureApi'
import FixtureCard from '../components/FixtureCard'

export default function Fixtures() {

    const [season, setSeason] = useState(null)
    const [matchday, setMatchday] = useState(null)
    const [fixtures, setFixtures] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    // Retrieve the current season and gameweek.
    useEffect(() => {
        getCurrentGameweek()
            .then(data => {
                setSeason(data.season)
                setMatchday(data.matchday)
            })
            .catch(() => {
                setError('Unable to retrieve the current gameweek.')
                setLoading(false)
            })
    }, [])

    // Retrieve fixtures whenever the selected gameweek changes.
    useEffect(() => {

        if (season === null || matchday === null) {
            return
        }

        let active = true

        getFixtures(season, matchday)
            .then(data => {
                if (active) {
                    setFixtures(data)
                }
            })
            .catch(() => {
                if (active) {
                    setError('Unable to retrieve fixtures.')
                }
            })
            .finally(() => {
                if (active) {
                    setLoading(false)
                }
            })

        // Prevent outdated requests from replacing newer results.
        return () => {
            active = false
        }

    }, [season, matchday])

    function changeGameweek(newMatchday) {

        if (newMatchday < 1 || newMatchday > 38
            || newMatchday === matchday) {
            return
        }

        setLoading(true)
        setError('')
        setFixtures([])
        setMatchday(newMatchday)
    }

    return (
        <div className="container py-4">

            <div className="dashboard-banner p-4 mb-4 rounded">

                <h1>Premier League Fixtures</h1>

                <p className="mb-0">
                    {season
                        ? `${season}/${season + 1} Season`
                        : 'Premier League'}
                </p>

            </div>

            {matchday !== null && (
                <div className="card shadow-sm mb-4">
                    <div className="card-body">

                        <div className="d-flex justify-content-between
                                        align-items-center gap-2">

                            <button
                                className="btn btn-outline-secondary"
                                disabled={matchday === 1}
                                onClick={() =>
                                    changeGameweek(matchday - 1)}
                            >
                                Previous
                            </button>

                            <select
                                className="form-select gameweek-select"
                                aria-label="Select gameweek"
                                value={matchday}
                                onChange={event =>
                                    changeGameweek(
                                        Number(event.target.value)
                                    )}
                            >
                                {Array.from(
                                    { length: 38 },
                                    (_, index) => index + 1
                                ).map(day => (
                                    <option key={day} value={day}>
                                        Gameweek {day}
                                    </option>
                                ))}
                            </select>

                            <button
                                className="btn btn-outline-secondary"
                                disabled={matchday === 38}
                                onClick={() =>
                                    changeGameweek(matchday + 1)}
                            >
                                Next
                            </button>

                        </div>

                    </div>
                </div>
            )}

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {loading ? (
                <div className="text-center py-5">

                    <div className="spinner-border" role="status">
                        <span className="visually-hidden">
                            Loading fixtures...
                        </span>
                    </div>

                    <p className="mt-3">Loading fixtures...</p>

                </div>
            ) : !error && (
                <>
                    <h5 className="mb-3">
                        {fixtures.length} fixtures
                    </h5>

                    {fixtures.length === 0 && (
                        <div className="alert alert-info">
                            No fixtures available for this gameweek.
                        </div>
                    )}

                    <div className="row">

                        {fixtures.map(fixture => (
                            <div
                                className="col-12 col-lg-6"
                                key={fixture.id}
                            >
                                <FixtureCard fixture={fixture} />
                            </div>
                        ))}

                    </div>
                </>
            )}

        </div>
    )
}