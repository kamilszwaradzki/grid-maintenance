import { useState } from 'react'

interface ConfirmButtonProps {
  label: string
  confirmLabel?: string
  pending?: boolean
  onConfirm: () => void
}

export function ConfirmButton({ label, confirmLabel = 'Na pewno?', pending, onConfirm }: ConfirmButtonProps) {
  const [asking, setAsking] = useState(false)

  if (!asking) {
    return (
      <button type="button" className="button button--danger" onClick={() => setAsking(true)}>
        {label}
      </button>
    )
  }
  return (
    <span className="confirm">
      <button type="button" className="button button--danger" disabled={pending} onClick={onConfirm}>
        {pending ? 'Usuwanie…' : confirmLabel}
      </button>
      <button type="button" className="button" onClick={() => setAsking(false)}>
        Anuluj
      </button>
    </span>
  )
}
