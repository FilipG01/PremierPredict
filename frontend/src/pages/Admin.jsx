import { useEffect, useState } from 'react'

import {
    getParticipants,
    updateMembershipStatus,
    synchroniseFootballData
} from '../api/adminApi'

export default function Admin() {

    const [participants, setParticipants] = useState([])
    const [loading, setLoading] = useState(true)
    const [updating, setUpdating] = useState(null)
    const [syncing, setSyncing] = useState(false)

    const [error, setError] = useState('')
    const [message, setMessage] = useState('')

    // Retrieve all participant accounts.
    useEffect(() => {

        let active = true

        getParticipants()
            .then(data => {

                if (active) {
                    setParticipants(data)
                }

            })
            .catch(() => {

                if (active) {
                    setError('Unable to retrieve participants.')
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

    async function changeStatus(participant, status) {

        if (status === 'INACTIVE') {

            const confirmed = window.confirm(
                `Deactivate ${participant.displayName}?`
            )

            if (!confirmed) {
                return
            }
        }

        setUpdating(participant.id)
        setError('')
        setMessage('')

        try {

            const updatedParticipant =
                await updateMembershipStatus(
                    participant.id,
                    status
                )

            setParticipants(previous =>
                previous.map(current =>
                    current.id === updatedParticipant.id
                        ? updatedParticipant
                        : current
                )
            )

            setMessage(
                `${participant.displayName}'s membership has been updated.`
            )

        } catch {

            setError('Unable to update participant membership.')

        } finally {

            setUpdating(null)
        }
    }

    async function handleSynchronisation() {

        setSyncing(true)
        setError('')
        setMessage('')

        try {

            await synchroniseFootballData()

            setMessage(
                'Football data and prediction points successfully updated.'
            )

        } catch {

            setError(
                'Synchronisation failed. Please try again later.'
            )

        } finally {

            setSyncing(false)
        }
    }

    const activeParticipants = participants.filter(
        participant => participant.membershipStatus === 'ACTIVE'
    ).length

    const pendingParticipants = participants.filter(
        participant => participant.membershipStatus === 'PENDING'
    ).length

    return (
        <div className="container py-4">

            <div className="dashboard-banner mb-4">

                <h1>Administration</h1>

                <p className="mb-0">
                    PremierPredict league management
                </p>

            </div>

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {message && (
                <div className="alert alert-success" role="status">
                    {message}
                </div>
            )}

            {loading && (
                <p>Loading participants...</p>
            )}

            {!loading && (

                <>

                    <div className="row g-3 mb-4">

                        <div className="col-md-4">
                            <div className="card p-3">
                                <p className="text-secondary mb-1">
                                    Total Participants
                                </p>
                                <h2>{participants.length}</h2>
                            </div>
                        </div>

                        <div className="col-md-4">
                            <div className="card p-3">
                                <p className="text-secondary mb-1">
                                    Active Participants
                                </p>
                                <h2>{activeParticipants}</h2>
                            </div>
                        </div>

                        <div className="col-md-4">
                            <div className="card p-3">
                                <p className="text-secondary mb-1">
                                    Pending Approval
                                </p>
                                <h2>{pendingParticipants}</h2>
                            </div>
                        </div>

                    </div>

                    <h4 className="mb-3">
                        Participant Management
                    </h4>

                    {participants.length === 0 ? (

                        <div className="alert alert-info">
                            No participant accounts have been registered.
                        </div>

                    ) : (

                        <div className="card standings-card mb-4">

                            <div className="table-responsive">

                                <table className="table align-middle mb-0">

                                    <thead>
                                    <tr>
                                        <th>Participant</th>
                                        <th>Email</th>
                                        <th>Status</th>
                                        <th>Registered</th>
                                        <th>Actions</th>
                                    </tr>
                                    </thead>

                                    <tbody>

                                    {participants.map(participant => (

                                        <tr key={participant.id}>

                                            <td className="fw-semibold">
                                                {participant.displayName}
                                            </td>

                                            <td>
                                                {participant.email}
                                            </td>

                                            <td>
                                                    <span className={
                                                        `membership-badge membership-${participant.membershipStatus.toLowerCase()}`
                                                    }>
                                                        {participant.membershipStatus}
                                                    </span>
                                            </td>

                                            <td>
                                                {new Date(
                                                    participant.createdAt
                                                ).toLocaleDateString('en-IE')}
                                            </td>

                                            <td>

                                                <div className="d-flex gap-2">

                                                    {participant.membershipStatus !== 'ACTIVE' && (

                                                        <button
                                                            className="btn btn-sm btn-outline-success"
                                                            disabled={updating !== null}
                                                            onClick={() =>
                                                                changeStatus(
                                                                    participant,
                                                                    'ACTIVE'
                                                                )
                                                            }
                                                        >
                                                            {participant.membershipStatus === 'PENDING'
                                                                ? 'Approve'
                                                                : 'Reactivate'}
                                                        </button>

                                                    )}

                                                    {participant.membershipStatus !== 'INACTIVE' && (

                                                        <button
                                                            className="btn btn-sm btn-outline-danger"
                                                            disabled={updating !== null}
                                                            onClick={() =>
                                                                changeStatus(
                                                                    participant,
                                                                    'INACTIVE'
                                                                )
                                                            }
                                                        >
                                                            {participant.membershipStatus === 'PENDING'
                                                                ? 'Reject'
                                                                : 'Deactivate'}
                                                        </button>

                                                    )}

                                                </div>

                                            </td>

                                        </tr>

                                    ))}

                                    </tbody>

                                </table>

                            </div>

                        </div>

                    )}

                </>

            )}

            <h4 className="mt-4 mb-3">
                Football Data Management
            </h4>

            <div className="card p-4">

                <h5>Manual Synchronisation</h5>

                <p className="text-secondary">

                    Retrieve the latest Premier League fixtures and
                    results, recalculate prediction points and update
                    gameweek bonuses.

                </p>

                <div>

                    <button
                        className="btn btn-premier"
                        disabled={syncing}
                        onClick={handleSynchronisation}
                    >
                        {syncing
                            ? 'Synchronising...'
                            : 'Synchronise Football Data'}
                    </button>

                </div>

            </div>

        </div>
    )
}