import { useSearchParams } from 'react-router'

export function useUrlFilters<K extends string>(keys: readonly K[]) {
  const [params, setParams] = useSearchParams()

  const filters = Object.fromEntries(keys.map((key) => [key, params.get(key) ?? ''])) as Record<K, string>
  const page = Math.max(0, Number(params.get('page')) || 0)

  const setFilter = (key: K, value: string) =>
    setParams(
      (previous) => {
        const next = new URLSearchParams(previous)
        if (value) next.set(key, value)
        else next.delete(key)
        next.delete('page')
        return next
      },
      { replace: true },
    )

  const setPage = (nextPage: number) =>
    setParams((previous) => {
      const next = new URLSearchParams(previous)
      if (nextPage > 0) next.set('page', String(nextPage))
      else next.delete('page')
      return next
    })

  return { filters, page, setFilter, setPage }
}
