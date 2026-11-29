import { createContext } from 'react'
import type { User } from './api'

export const UserContext = createContext<User | null>(null)
