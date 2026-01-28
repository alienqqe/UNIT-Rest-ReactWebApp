import { Major } from '../types/Major'

export type MajorRaw = {
  id: unknown
  name: unknown
  code: unknown
  years_of_study: unknown
  yearsOfStudy?: unknown
}

export const mapMajors = (raw: MajorRaw[]): Major[] =>
  raw.map((m) => {
    const yearsRaw = m.yearsOfStudy ?? m.years_of_study
    const years = Number(yearsRaw)

    return {
      id: Number(m.id),
      name: String(m.name).trim(),
      code: String(m.code),
      yearsOfStudy: Number.isFinite(years) ? years : null,
    }
  })
