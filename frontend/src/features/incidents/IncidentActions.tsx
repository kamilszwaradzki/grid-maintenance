import { useState } from 'react'
import { errorMessage } from '../../api/errors'
import { usePerformIncidentAction, type ActionOption, type Incident } from './api'
import { actionLabels } from './labels'

export function IncidentActions({ incident }: { incident: Incident }) {
  const perform = usePerformIncidentAction(incident.id)
  const [comment, setComment] = useState('')
  const [missingCommentFor, setMissingCommentFor] = useState<ActionOption | null>(null)

  if (incident.availableActions.length === 0) return null

  const run = (option: ActionOption) => {
    const text = comment.trim()
    if (option.commentRequired && !text) {
      setMissingCommentFor(option)
      return
    }
    setMissingCommentFor(null)
    perform.mutate(
      { action: option.action, comment: text || null, version: incident.version },
      { onSuccess: () => setComment('') },
    )
  }

  return (
    <div className="panel">
      <h3>Zmień status</h3>
      {perform.isError && (
        <p className="error-box" role="alert">
          {errorMessage(perform.error)}
        </p>
      )}
      <label className="field">
        <span>Komentarz</span>
        <textarea
          rows={3}
          value={comment}
          maxLength={2000}
          onChange={(e) => setComment(e.target.value)}
          aria-invalid={!!missingCommentFor}
          placeholder="Co zostało zrobione albo dlaczego"
        />
        {missingCommentFor && (
          <small className="field__error">
            Komentarz jest wymagany dla akcji „{actionLabels[missingCommentFor.action]}”
          </small>
        )}
      </label>
      <div className="page-header__actions">
        {incident.availableActions.map((option) => (
          <button
            key={option.action}
            type="button"
            className={option.action === 'REJECT' ? 'button button--danger' : 'button button--primary'}
            disabled={perform.isPending}
            onClick={() => run(option)}
          >
            {actionLabels[option.action]}
            {option.commentRequired && ' *'}
          </button>
        ))}
      </div>
      <p className="muted hint">* wymaga komentarza</p>
    </div>
  )
}
