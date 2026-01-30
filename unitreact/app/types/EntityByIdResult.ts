import { Major } from './Major'
import { User } from './User'
import { Room } from './Room'

export type EntityByIdResult =
  | Major
  | User
  | Room
  | Record<string, unknown>
  | null
