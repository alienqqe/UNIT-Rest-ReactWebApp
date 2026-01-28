import { Gender, Role, User } from '../types/User'

export type UserRaw = {
  id: unknown
  name: unknown
  surname: unknown
  email: unknown
  gender: unknown
  birthdate: unknown
  active: unknown
  role: unknown
}

export const mapUsers = (raw: UserRaw[]): User[] =>
  raw.map((u) => ({
    id: Number(u.id),
    name: String(u.name),
    surname: String(u.surname),
    email: String(u.email).toLowerCase(),
    gender: (u.gender as Gender) ?? 'UNKNOWN',
    birthdate: new Date(u.birthdate as string),
    active: Boolean(u.active),
    role: (u.role as Role) ?? 'STUDENT',
  }))
