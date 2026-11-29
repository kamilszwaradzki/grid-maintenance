import { useState } from 'react'
import { errorMessage } from '../../api/errors'
import { useUsers } from '../users/api'
import { useAssignIncident, type Incident } from './api'

export function AssignPanel({ incident }: { incident: Incident }) {
  const technicians = useUsers('TECHNICIAN', { enabled: incident.canAssign })
  const assign = useAssignIncident(incident.id)
  const [assigneeId, setAssigneeId] = useState(incident.assignee?.id ?? '')

  if (!incident.canAssign) return null

  return (
    <div className="panel">
      <h3>Przydział</h3>
      {assign.isError && (
        <p className="error-box" role="alert">
          {errorMessage(assign.error)}
        </p>
      )}
      <div className="filters">
        <select value={assigneeId} onChange={(e) => setAssigneeId(e.target.value)} aria-label="Technik">
          <option value="">– wybierz technika –</option>
          {technicians.data
            ?.filter((user) => user.enabled)
            .map((user) => (
              <option key={user.id} value={user.id}>
                {user.fullName}
              </option>
            ))}
        </select>
        <button
          type="button"
          className="button"
          disabled={!assigneeId || assigneeId === incident.assignee?.id || assign.isPending}
          onClick={() => assign.mutate({ assigneeId, version: incident.version })}
        >
          Przydziel
        </button>
      </div>
    </div>
  )
}
