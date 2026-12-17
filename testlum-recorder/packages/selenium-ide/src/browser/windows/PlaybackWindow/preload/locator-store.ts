import { XMLParser } from 'fast-xml-parser'
import fs from 'fs'
import path from 'path'

export interface Locator {
  type: 'xpath' | 'id' | 'cssSelector' | 'text' | 'className'
  value: string
}

export interface Store {
  store: {
    locator: Locator[]
  }
}

type ChangeCallback = (store: Store | undefined) => void

const WATCH_DEBOUNCE_MS = 200
const REWATCH_DELAY_MS = 1000
const MAX_REWATCH_ATTEMPTS = 5

const parser = new XMLParser({
  ignoreAttributes: false,
  attributeNamePrefix: '',
  parseAttributeValue: false,
  isArray: (name: string) =>
    name === 'LocatorStoreEntry' || name === 'option',
})

export class LocatorStore {
  private readonly filePath: string
  private readonly enabled: boolean
  private currentStore: Store | undefined
  private lastRawXml: string | undefined
  private watcher: fs.FSWatcher | undefined
  private retryTimer: ReturnType<typeof setInterval> | undefined
  private debounceTimer: ReturnType<typeof setTimeout> | undefined
  private rewatchAttempts = 0
  private readonly callbacks = new Set<ChangeCallback>()

  constructor(filePath: string, enabled = true) {
    this.filePath = filePath
    this.enabled = enabled
    if (!this.enabled) return
    this.currentStore = this.load()
    this.watch()
  }

  getStore(): Store | undefined {
    return this.currentStore
  }

  onChange(cb: ChangeCallback): () => void {
    this.callbacks.add(cb)
    return () => this.callbacks.delete(cb)
  }

  cleanup(): void {
    this.watcher?.close()
    this.watcher = undefined
    if (this.retryTimer !== undefined) {
      clearInterval(this.retryTimer)
      this.retryTimer = undefined
    }
    if (this.debounceTimer !== undefined) {
      clearTimeout(this.debounceTimer)
      this.debounceTimer = undefined
    }
    this.callbacks.clear()
  }

  private load(): Store | undefined {
    try {
      if (!fs.existsSync(this.filePath)) return this.currentStore
      const xml = fs.readFileSync(this.filePath, 'utf-8')
      this.lastRawXml = xml
      return this.transform(parser.parse(xml))
    } catch {
      return this.currentStore
    }
  }

  private reloadIfChanged(): void {
    let xml: string
    try {
      if (!fs.existsSync(this.filePath)) return
      xml = fs.readFileSync(this.filePath, 'utf-8')
    } catch {
      return
    }

    if (xml === this.lastRawXml) return

    this.lastRawXml = xml
    try {
      this.currentStore = this.transform(parser.parse(xml))
    } catch {
      return
    }
    this.rewatchAttempts = 0
    this.callbacks.forEach((cb) => cb(this.currentStore))
  }

  private transform(parsed: any): Store | undefined {
    try {
      const entries: any[] =
        parsed?.project?.component?.option?.[0]?.list?.LocatorStoreEntry ?? []
      const locators: Locator[] = entries
        .map((entry: any) => {
          const opts: any[] = Array.isArray(entry.option) ? entry.option : []
          const optMap: Record<string, string> = {}
          for (const opt of opts) {
            if (opt?.name && opt?.value !== undefined) {
              optMap[opt.name] = String(opt.value)
            }
          }
          return {
            type: optMap['locatorType'] as Locator['type'],
            value: optMap['value'] ?? '',
          }
        })
        .filter((loc) => loc.type && loc.value)
      return { store: { locator: locators } }
    } catch {
      return undefined
    }
  }

  private scheduleReload(): void {
    if (this.debounceTimer !== undefined) return
    this.debounceTimer = setTimeout(() => {
      this.debounceTimer = undefined
      this.reloadIfChanged()
    }, WATCH_DEBOUNCE_MS)
  }

  private watch(): void {
    const dir = path.dirname(this.filePath)

    try {
      this.watcher = fs.watch(dir, () => this.scheduleReload())
      this.watcher.on('error', () => this.rewatch())
    } catch {
      this.startRetryPolling()
    }
  }

  private startRetryPolling(): void {
    if (this.retryTimer !== undefined) return
    this.retryTimer = setInterval(() => {
      if (!fs.existsSync(this.filePath)) return
      clearInterval(this.retryTimer as ReturnType<typeof setInterval>)
      this.retryTimer = undefined
      this.reloadIfChanged()
      this.watch()
    }, REWATCH_DELAY_MS)
  }

  private rewatch(): void {
    this.watcher?.close()
    this.watcher = undefined
    if (this.rewatchAttempts >= MAX_REWATCH_ATTEMPTS) {
      this.startRetryPolling()
      return
    }
    this.rewatchAttempts++
    this.watch()
  }
}
