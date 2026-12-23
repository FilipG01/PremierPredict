import { useState, useEffect } from 'react'
import PredictionForm from './PredictionForm'
import useAuth from '../context/useAuth'

export default function FixtureCard({fixture, prediction, onPredictionChange}) {

    const [currentTime, setCurrentTime] = useState(() => Date.now())

    useEffect(() => {
        const interval = setInterval(() => {
            setCurrentTime(Date.now())
        }, 1000)

        return () => clearInterval(interval)
    }, [])

    const kickoff = new Date(fixture.kickoffTime)

    const predictionOpen = fixture.predictionOpen
        && kickoff.getTime() > currentTime

    const finished = fixture.status === 'FINISHED'

    const hasResult = finished
        && fixture.homeScore !== null
        && fixture.awayScore !== null

    const { user } = useAuth()

    const canParticipate = user?.role === 'PARTICIPANT'
        && user?.membershipStatus === 'ACTIVE'

    function getStatusLabel() {
        switch (fixture.status) {
            case 'FINISHED':
                return 'Full time'
            case 'TIMED':
            case 'SCHEDULED':
                return 'Upcoming'
            case 'IN_PLAY':
                return 'In progress'
            case 'PAUSED':
                return 'Half time'
            case 'POSTPONED':
                return 'Postponed'
            case 'CANCELLED':
                return 'Cancelled'
            default:
                return fixture.status
        }
    }

    return (
        <div className="card fixture-card shadow-sm mb-3">
            <div className="card-body">

                <div className="d-flex justify-content-between
                                align-items-center mb-3 gap-2">

                    <small className="text-secondary">
                        {kickoff.toLocaleDateString('en-IE', {
                            weekday: 'short',
                            day: 'numeric',
                            month: 'short'
                        })}
                        {' · '}
                        {kickoff.toLocaleTimeString('en-IE', {
                            hour: '2-digit',
                            minute: '2-digit'
                        })}
                    </small>

                    <span className="badge text-bg-light">
                        {getStatusLabel()}
                    </span>

                </div>

                <div className="fixture-matchup">

                    <div className="fixture-team">
                        {fixture.homeTeam.crestUrl && (
                            <img
                                src={fixture.homeTeam.crestUrl}
                                alt=""
                                className="team-crest"
                                loading="lazy"
                            />
                        )}

                        <span>
                            {fixture.homeTeam.shortName
                                || fixture.homeTeam.name}
                        </span>
                    </div>

                    <div className="fixture-score">
                        {hasResult
                            ? `${fixture.homeScore} - ${fixture.awayScore}`
                            : 'VS'}
                    </div>

                    <div className="fixture-team">
                        {fixture.awayTeam.crestUrl && (
                            <img
                                src={fixture.awayTeam.crestUrl}
                                alt=""
                                className="team-crest"
                                loading="lazy"
                            />
                        )}

                        <span>
                            {fixture.awayTeam.shortName
                                || fixture.awayTeam.name}
                        </span>
                    </div>

                </div>

                <hr />

                <div className="text-center">

                    {predictionOpen ? (
                        <span className="badge text-bg-success">
                            Predictions open
                        </span>
                    ) : (
                        <span className="badge text-bg-secondary">
                            Predictions closed
                        </span>
                    )}
                    {user?.role === 'PARTICIPANT' && (
                        <PredictionForm
                            key={`${fixture.id}-${prediction?.id ?? 'new'}`}
                            fixture={fixture}
                            prediction={prediction}
                            predictionOpen={predictionOpen && canParticipate}
                            onPredictionChange={onPredictionChange}
                        />
                    )}

                </div>

            </div>
        </div>
    )
}