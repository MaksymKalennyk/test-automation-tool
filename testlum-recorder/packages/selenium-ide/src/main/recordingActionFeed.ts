export interface RecordedActionEntry {
  id: string
  command: string
  comment: string
  value: string
  target: string
  createdAt: string
}

const maxHistorySize = 50

const state = {
  showPopups: true,
  history: [] as RecordedActionEntry[],
}

export const getRecordedActionHistory = (): RecordedActionEntry[] => [
  ...state.history,
]

export const addRecordedActionHistoryEntries = (
  entries: RecordedActionEntry[]
): { added: RecordedActionEntry[]; removedIds: string[] } => {
  if (!entries.length) return { added: [], removedIds: [] }

  const normalizedEntries = entries.filter((entry) => entry.command.length > 0)
  if (!normalizedEntries.length) return { added: [], removedIds: [] }

  const removedIds: string[] = []
  for (const entry of normalizedEntries) {
    if (entry.command === 'input' && entry.target) {
      const last = state.history[0]
      if (last && last.command === 'click' && last.target === entry.target) {
        state.history = state.history.slice(1)
        removedIds.push(last.id)
      }
    }
  }

  state.history = [...normalizedEntries.reverse(), ...state.history].slice(
    0,
    maxHistorySize
  )
  return { added: normalizedEntries, removedIds }
}

export const isRecordPopupEnabled = (): boolean => state.showPopups

export const setRecordPopupEnabled = (enabled: boolean) => {
  state.showPopups = enabled
}
