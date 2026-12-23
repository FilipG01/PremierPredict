import { useEffect, useState } from 'react'
import { getStandings } from '../api/standingsApi'
import StandingsTable from '../components/StandingsTable'

export default function Standings() {

    const [standings, setStandings] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {

        let active = true

        getStandings()
            .then(data => {

                if (active) {
                    setStandings(data)
                }

            })
            .catch(() => {

                if (active) {
                    setError('Unable to retrieve league standings.')
                }

            })
            .finally(() => {

                if (active) {
                    setLoading(false)
                }

            })

        return () => {
            active = false
        }

    }, [])

    return (
        <div className="container py-4">

            <div className="dashboard-banner mb-4">
                <h1>League Standings</h1>
                <p className="mb-0">
                    PremierPredict prediction league
                </p>
            </div>

            {loading && (
                <p>Loading standings...</p>
            )}

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {!loading && !error && (
                <StandingsTable standings={standings} />
            )}

            <div className="standings-legend mt-3">

                <span><strong>FS</strong> Full Scores</span>
                <span><strong>HS</strong> Half Scores</span>
                <span><strong>NS</strong> No Scores</span>
                <span><strong>BP</strong> Bonus Points</span>
                <span><strong>PTS</strong> Total Points</span>

            </div>

        </div>
    )
}