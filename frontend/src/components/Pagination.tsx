interface PaginationProps {
  page: number
  totalPages: number
  onChange: (page: number) => void
}

export function Pagination({ page, totalPages, onChange }: PaginationProps) {
  if (totalPages <= 1) return null
  return (
    <nav className="pagination" aria-label="Stronicowanie">
      <button type="button" className="button" disabled={page === 0} onClick={() => onChange(page - 1)}>
        Poprzednia
      </button>
      <span>
        Strona {page + 1} z {totalPages}
      </span>
      <button
        type="button"
        className="button"
        disabled={page >= totalPages - 1}
        onClick={() => onChange(page + 1)}
      >
        Następna
      </button>
    </nav>
  )
}
