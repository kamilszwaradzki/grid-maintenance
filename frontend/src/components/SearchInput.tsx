import { useEffect, useRef, useState, type ChangeEvent } from 'react'

interface SearchInputProps {
  value: string
  onSearch: (value: string) => void
  label: string
  placeholder?: string
  delayMs?: number
}

export function SearchInput({ value, onSearch, label, placeholder, delayMs = 300 }: SearchInputProps) {
  const [text, setText] = useState(value)
  const [lastValue, setLastValue] = useState(value)
  const timer = useRef<number | undefined>(undefined)

  // the URL changed from outside (back button, link), so show what it says
  if (value !== lastValue) {
    setLastValue(value)
    if (value !== text.trim()) setText(value)
  }

  useEffect(() => () => window.clearTimeout(timer.current), [])

  const onChange = (event: ChangeEvent<HTMLInputElement>) => {
    const next = event.target.value
    setText(next)
    window.clearTimeout(timer.current)
    timer.current = window.setTimeout(() => onSearch(next.trim()), delayMs)
  }

  return (
    <input
      type="search"
      className="search-input"
      value={text}
      onChange={onChange}
      placeholder={placeholder}
      aria-label={label}
    />
  )
}
