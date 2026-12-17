import { useEffect } from 'react'
import { clipboard } from 'electron'

export const useClipboardHandler = () => {
  useEffect(() => {
    const handleClipboard = (e: KeyboardEvent) => {
      const el = e.target
      if (
        !(el instanceof HTMLInputElement || el instanceof HTMLTextAreaElement)
      ) {
        return
      }
      const mod = e.ctrlKey || e.metaKey
      if (!mod) {
        return
      }
      const key = e.key.toLowerCase()
      if (!['c', 'x', 'v', 'a'].includes(key)) {
        return
      }

      const start = el.selectionStart ?? 0
      const end = el.selectionEnd ?? el.value.length
      const proto =
        el instanceof HTMLInputElement
          ? HTMLInputElement.prototype
          : HTMLTextAreaElement.prototype
      const setter = Object.getOwnPropertyDescriptor(proto, 'value')?.set

      if (key === 'c') {
        const selected = el.value.slice(start, end)
        if (selected) {
          clipboard.writeText(selected)
        }
      } else if (key === 'x') {
        const selected = el.value.slice(start, end)
        if (selected) {
          clipboard.writeText(selected)
          setter?.call(el, el.value.slice(0, start) + el.value.slice(end))
          el.dispatchEvent(new Event('input', { bubbles: true }))
          el.setSelectionRange(start, start)
          e.preventDefault()
        }
      } else if (key === 'v') {
        const text = clipboard.readText()
        if (text) {
          setter?.call(
            el,
            el.value.slice(0, start) + text + el.value.slice(end)
          )
          el.dispatchEvent(new Event('input', { bubbles: true }))
          el.setSelectionRange(start + text.length, start + text.length)
          e.preventDefault()
        }
      } else if (key === 'a') {
        el.select()
        e.preventDefault()
      }
    }
    window.addEventListener('keydown', handleClipboard)
    return () => window.removeEventListener('keydown', handleClipboard)
  }, [])
}
