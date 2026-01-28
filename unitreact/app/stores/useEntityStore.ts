import { create } from 'zustand'

type entityState = {
  entitySelected: string
  setEntity: (newEntity: string) => void
}

export const useEntityStore = create<entityState>((set) => ({
  entitySelected: 'rooms',
  setEntity: (newEntity) => set(() => ({ entitySelected: newEntity })),
}))
