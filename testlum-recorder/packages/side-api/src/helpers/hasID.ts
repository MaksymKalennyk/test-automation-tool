export const hasID = (id: string) => (obj: { id: string }) => obj.id === id
export const hasPath = (filePath: string) => (obj: { filePath: string }) =>
  obj.filePath === filePath

export const notHasID = (id: string) => (obj: { id: string }) => obj.id !== id

export const notHasPath = (filePath: string) => (obj: { filePath: string }) =>
  obj.filePath !== filePath
