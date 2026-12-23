import useAuth from '../context/useAuth'

export default function StandingsTable({ standings }) {

    const { user } = useAuth()

    if (standings.length === 0) {

        return (
            <div className="alert alert-info">
                No participants are currently available.
            </div>
        )
    }

    return (
        <div className="card standings-card">
            <div className="table-responsive">
                <table className="table standings-table align-middle mb-0">
                    <thead>
                    <tr>
                        <th scope="col">#</th>
                        <th scope="col">Participant</th>
                        <th scope="col">FS</th>
                        <th scope="col">HS</th>
                        <th scope="col">NS</th>
                        <th scope="col">BP</th>
                        <th scope="col">PTS</th>
                    </tr>
                    </thead>

                    <tbody>

                    {standings.map(participant => (

                        <tr
                            key={participant.userId}
                            className={
                                participant.userId === user?.id
                                    ? 'current-participant'
                                    : ''
                            }
                        >

                            <td>{participant.position}</td>

                            <td className="participant-name">

                                {participant.displayName}

                                {participant.userId === user?.id && (
                                    <small className="ms-2">
                                        (You)
                                    </small>
                                )}

                            </td>

                            <td>{participant.fullScores}</td>
                            <td>{participant.halfScores}</td>
                            <td>{participant.noScores}</td>
                            <td>{participant.bonusPoints}</td>

                            <td className="standings-points">
                                {participant.totalPoints}
                            </td>

                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </div>
    )
}