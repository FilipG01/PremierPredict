import { useEffect, useState } from 'react'

import { getCurrentGameweek } from '../api/fixtureApi'
import { getGameweekResults } from '../api/gameweekApi'

import StandingsTable from '../components/StandingsTable'

export default function GameweekResults() {

    const [season, setSeason] = useState(null)
    const [matchday, setMatchday] = useState(null)
    const [results, setResults] = useState(null)

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    // Retrieve the current gameweek when the page opens.
    useEffect(() => {

        let active = true

        getCurrentGameweek()
            .then(data => {

                if (active) {
                    setSeason(data.season)
                    setMatchday(data.matchday)
                }

            })
            .catch(() => {

                if (active) {
                    setError('Unable to retrieve the current gameweek.')
                    setLoading(false)
                }

            })

        return () => {
            active = false
        }

    }, [])

    // Retrieve results whenever the selected gameweek changes.
    useEffect(() => {

        if (season === null || matchday === null) {
            return
        }

        let active = true

        getGameweekResults(season, matchday)
            .then(data => {

                if (active) {
                    setResults(data)
                }

            })
            .catch(() => {

                if (active) {
                    setError('Unable to retrieve gameweek results.')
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

    }, [season, matchday])

    function changeGameweek(newMatchday) {

        if (newMatchday < 1 || newMatchday > 38
            || newMatchday === matchday) {
            return
        }

        setLoading(true)
        setError('')
        setResults(null)
        setMatchday(newMatchday)
    }

    const winners = results?.status === 'COMPLETED'
        ? results.standings.filter(
            participant => participant.position === 1
                && participant.totalPoints > 0
        )
        : []

    return (
        <div className="container py-4">

            <div className="dashboard-banner mb-4">

                <h1>Gameweek Results</h1>

                <p className="mb-0">
                    {season
                        ? `${season}/${String(season + 1).slice(-2)} Season`
                        : 'PremierPredict prediction league'}
                </p>

            </div>

            {matchday !== null && (

                <div className="d-flex justify-content-center align-items-center gap-3 mb-4">

                    <button
                        className="btn btn-outline-secondary"
                        disabled={matchday === 1}
                        onClick={() => changeGameweek(matchday - 1)}
                    >
                        Previous
                    </button>

                    <select
                        className="form-select gameweek-select"
                        aria-label="Select gameweek"
                        value={matchday}
                        onChange={event =>
                            changeGameweek(Number(event.target.value))}
                    >

                        {Array.from({ length: 38 }, (_, index) => (

                            <option
                                key={index + 1}
                                value={index + 1}
                            >
                                Gameweek {index + 1}
                            </option>

                        ))}

                    </select>

                    <button
                        className="btn btn-outline-secondary"
                        disabled={matchday === 38}
                        onClick={() => changeGameweek(matchday + 1)}
                    >
                        Next
                    </button>

                </div>

            )}

            {loading && (
                <p>Loading gameweek results...</p>
            )}

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {!loading && !error && results && (

                <>

                    <div className="gameweek-summary mb-3">

                        <span className={
                            `gameweek-status status-${results.status.toLowerCase()}`
                        }>
                            {results.status.replaceAll('_', ' ')}
                        </span>

                        <span className="text-secondary">
                            {results.completedFixtures}
                            {' / '}
                            {results.totalFixtures} fixtures resolved
                        </span>

                    </div>

                    {results.status === 'IN_PROGRESS' && (

                        <div className="alert alert-info">
                            Results are provisional until all fixtures
                            have been completed.
                        </div>

                    )}

                    <StandingsTable standings={results.standings} />

                    {winners.length > 0 && (

                        <div className="gameweek-winner mt-4">

                            <h5>
                                {winners.length === 1
                                    ? 'Gameweek Winner'
                                    : 'Joint Gameweek Winners'}
                            </h5>

                            <strong>
                                {winners.map(
                                    participant => participant.displayName
                                ).join(', ')}
                            </strong>

                            <p className="mb-0 mt-1">
                                {winners[0].totalPoints} points
                            </p>

                        </div>

                    )}

                    {results.status === 'COMPLETED'
                        && winners.length === 0 && (

                            <div className="alert alert-secondary mt-4">
                                No participants earned points this gameweek.
                            </div>

                        )}

                </>

            )}

        </div>
    )
}