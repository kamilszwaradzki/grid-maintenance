import { Link } from 'react-router'

export function NotFoundPage() {
  return (
    <section>
      <h2>Nie znaleziono strony</h2>
      <Link to="/sites">Wróć do listy stacji</Link>
    </section>
  )
}
