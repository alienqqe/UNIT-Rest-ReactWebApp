import { mapMajors } from '../mapMajors'

describe('mapMajors', () => {
  it('maps valid numbers', () => {
    const result = mapMajors([
      { id: '1', name: 'A', code: 'C', years_of_study: '3' },
    ] as any)
    expect(result[0].yearsOfStudy).toBe(3)
  })

  it('sets null when years missing or NaN', () => {
    const result = mapMajors([
      { id: '2', name: 'B', code: 'X', years_of_study: 'abc' },
    ] as any)
    expect(result[0].yearsOfStudy).toBeNull()
  })
})
