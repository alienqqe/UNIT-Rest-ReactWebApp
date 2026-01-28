export type Gender = 'MALE' | 'FEMALE' | 'UNKNOWN'
export type Role = 'ADMIN' | 'STUDENT' | 'INSTRUCTOR'

export interface User {
  id: number
  name: string
  surname: string
  email: string
  gender: Gender
  birthdate: Date
  active: boolean
  role: Role
}
