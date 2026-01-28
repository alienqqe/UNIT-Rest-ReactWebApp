import { Room } from '../types/Room'

export type RoomRaw = {
  id: unknown
  code: unknown
  location: unknown
  capacity: unknown
}

export const mapRooms = (raw: RoomRaw[]): Room[] =>
  raw.map((r) => ({
    id: Number(r.id),
    code: String(r.code),
    location: String(r.location),
    capacity:
      r.capacity == null || !Number.isFinite(Number(r.capacity))
        ? null
        : Number(r.capacity),
  }))
