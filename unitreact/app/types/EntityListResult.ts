import { Major } from './Major'
import { User } from './User'
import { Room } from './Room'

export type EntityListResult =
  | Major[]
  | User[]
  | Room[]
  | Record<string, unknown>[]
