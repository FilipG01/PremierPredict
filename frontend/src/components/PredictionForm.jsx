import { useState } from 'react'

import {
    createPrediction,
    updatePrediction,
    deletePrediction
} from '../api/predictionApi'

export default function PredictionForm({
                                           fixture,
                                           prediction,
                                           predictionOpen,
                                           onPredictionChange
                                       }) {

    const [homeScore, setHomeScore] = useState(
        prediction?.predictedHomeScore ?? ''
    )

    const [awayScore, setAwayScore] = useState(
        prediction?.predictedAwayScore ?? ''
    )

    const [editing, setEditing] = useState(false)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')

    function handleError(exception) {

        const status = exception.response?.status

        switch (status) {
            case 400:
                setError('Please enter valid scores between 0 and 99.')
                break
            case 401:
                setError('Please log in again.')
                break
            case 403:
                setError('Active membership is required.')
                break
            case 404:
                setError('Prediction not found. Please refresh the page.')
                break
            case 409:
                setError('Prediction conflict or deadline passed.')
                break
            case 503:
                setError('Fixture data is outdated. Please try again later.')
                break
            default:
                setError('Unable to complete the request.')
        }
    }

    async function handleSubmit(event) {

        event.preventDefault()

        setError('')

        const home = Number(homeScore)
        const away = Number(awayScore)

        if (homeScore === '' || awayScore === ''
            || !Number.isInteger(home)
            || !Number.isInteger(away)
            || home < 0 || home > 99
            || away < 0 || away > 99) {

            setError('Enter two whole numbers between 0 and 99.')
            return
        }

        const request = {
            predictedHomeScore: home,
            predictedAwayScore: away
        }

        setSaving(true)

        try {

            const savedPrediction = prediction
                ? await updatePrediction(prediction.id, request)
                : await createPrediction(fixture.id, request)

            onPredictionChange(fixture.id, savedPrediction)

            setEditing(false)

        } catch (exception) {
            handleError(exception)
        } finally {
            setSaving(false)
        }
    }

    async function handleDelete() {

        if (!window.confirm('Delete this prediction?')) {
            return
        }

        setSaving(true)
        setError('')

        try {

            await deletePrediction(prediction.id)

            onPredictionChange(fixture.id, null)

            setHomeScore('')
            setAwayScore('')
            setEditing(false)

        } catch (exception) {
            handleError(exception)
        } finally {
            setSaving(false)
        }
    }

    function cancelEditing() {
        setHomeScore(prediction.predictedHomeScore)
        setAwayScore(prediction.predictedAwayScore)
        setEditing(false)
        setError('')
    }

    return (
        <div className="prediction-section">

            {error && (
                <div className="alert alert-danger py-2" role="alert">
                    {error}
                </div>
            )}

            {prediction && (!editing || !predictionOpen) ? (

                <div className="text-center">

                    <small className="text-secondary">
                        Your prediction
                    </small>

                    <div className="prediction-saved-score">
                        {prediction.predictedHomeScore}
                        {' - '}
                        {prediction.predictedAwayScore}
                    </div>

                    {prediction.scoreType && (
                        <div className="prediction-result mb-3">
                            <span className={
                                `prediction-result-badge score-${prediction.scoreType.toLowerCase()}`
                            }>
                                {prediction.scoreType}
                            </span>

                            <span>
                                {prediction.points}
                                {prediction.points === 1 ? ' point' : ' points'}
                            </span>
                        </div>
                    )}

                    {predictionOpen && (
                        <div className="d-flex justify-content-center gap-2">

                            <button
                                className="btn btn-outline-secondary btn-sm"
                                disabled={saving}
                                onClick={() => setEditing(true)}
                            >
                                Edit
                            </button>

                            <button
                                className="btn btn-outline-danger btn-sm"
                                disabled={saving}
                                onClick={handleDelete}
                            >
                                Delete
                            </button>

                        </div>
                    )}

                </div>

            ) : predictionOpen ? (

                <form onSubmit={handleSubmit}>

                    <p className="text-center mb-2">
                        {prediction
                            ? 'Edit your prediction'
                            : 'Enter your prediction'}
                    </p>

                    <div className="prediction-inputs">

                        <input
                            type="number"
                            className="form-control prediction-input"
                            min="0"
                            max="99"
                            step="1"
                            required
                            aria-label="Predicted home score"
                            value={homeScore}
                            disabled={saving}
                            onChange={event =>
                                setHomeScore(event.target.value)}
                        />

                        <strong>-</strong>

                        <input
                            type="number"
                            className="form-control prediction-input"
                            min="0"
                            max="99"
                            step="1"
                            required
                            aria-label="Predicted away score"
                            value={awayScore}
                            disabled={saving}
                            onChange={event =>
                                setAwayScore(event.target.value)}
                        />

                    </div>

                    <div className="d-flex justify-content-center gap-2 mt-3">

                        <button
                            type="submit"
                            className="btn btn-premier btn-sm"
                            disabled={saving}
                        >
                            {saving
                                ? 'Saving...'
                                : prediction
                                    ? 'Save changes'
                                    : 'Submit prediction'}
                        </button>

                        {editing && (
                            <button
                                type="button"
                                className="btn btn-outline-secondary btn-sm"
                                disabled={saving}
                                onClick={cancelEditing}
                            >
                                Cancel
                            </button>
                        )}

                    </div>

                </form>

            ) : (

                <p className="text-secondary text-center mb-0">
                    No prediction submitted
                </p>

            )}

        </div>
    )
}