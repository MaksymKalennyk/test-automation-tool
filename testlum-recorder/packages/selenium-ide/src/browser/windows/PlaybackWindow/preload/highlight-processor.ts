import path from 'path'
import { LocatorStore, Store } from './locator-store'
import { DocumentLike, ElementScanner } from './element-scanner'
import { HighlightApplier } from './highlight-applier'

const ASSERT_AND_IMAGE_BANNER_ID = 'testlum-recording-hint-container'
const LOCATOR_STORE_RELATIVE_PATH = path.join('.idea', 'locatorStore.xml')

export default class HighlightProcessor {
  private readonly locatorStore: LocatorStore
  private readonly elementScanner: ElementScanner
  private readonly highlightApplier: HighlightApplier
  private readonly unsubscribers: Array<() => void> = []
  private running = false

  constructor(forCovered: boolean) {
    const basePath = process.env.PROJECT_BASE_PATH || ''
    const filePath = path.join(basePath, LOCATOR_STORE_RELATIVE_PATH)
    this.locatorStore = new LocatorStore(filePath, Boolean(basePath))
    this.elementScanner = new ElementScanner()
    this.highlightApplier = new HighlightApplier(forCovered)

    this.unsubscribers.push(
      this.locatorStore.onChange(() => this.process()),
      this.elementScanner.onChange(() => this.process())
    )

    this.process()
  }

  public cleanup(): void {
    this.unsubscribers.forEach((unsub) => unsub())
    this.locatorStore.cleanup()
    this.elementScanner.cleanup()
    this.highlightApplier.cleanup()
  }

  private process(): void {
    if (this.running) return
    if (!document.body) return

    const store = this.locatorStore.getStore()
    if (!store) return

    this.running = true
    try {
      const roots = this.elementScanner.collectRoots()
      const { elements, coverageAliases, visualTargets } =
        this.elementScanner.scanInteractiveElements(
          ASSERT_AND_IMAGE_BANNER_ID,
          roots
        )
      const covered = this.getCoveredElements(store, roots)
      coverageAliases.forEach((representative, member) => {
        if (covered.has(member)) covered.add(representative)
      })
      this.elementScanner.suppress(() =>
        this.highlightApplier.updateHighlights(elements, covered, visualTargets)
      )
    } finally {
      this.running = false
    }
  }

  private getCoveredElements(
    store: Store,
    roots: DocumentLike[]
  ): Set<HTMLElement> {
    const covered = new Set<HTMLElement>()
    const locators = store.store.locator || []

    locators.forEach((loc) => {
      try {
        if (loc.type === 'xpath') {
          this.evaluateXpath(loc.value, document).forEach((el) =>
            covered.add(el)
          )
          return
        }

        if (loc.type === 'text') {
          const escaped = this.escapeXPathString(loc.value)
          this.evaluateXpath(`//*[text()=${escaped}]`, document).forEach((el) =>
            covered.add(el)
          )
          return
        }

        const selector = this.toSelector(loc.type, loc.value)
        if (!selector) return

        roots.forEach((root) => {
          root
            .querySelectorAll<HTMLElement>(selector)
            .forEach((el) => covered.add(el))
        })
      } catch {
        // ignore invalid selectors / xpath
      }
    })

    return covered
  }

  private toSelector(type: string, value: string): string | null {
    switch (type) {
      case 'id':
        return `#${CSS.escape(value)}`
      case 'className':
        return `.${value}`
      case 'cssSelector':
        return value
      default:
        return null
    }
  }

  private evaluateXpath(query: string, doc: Document): HTMLElement[] {
    const results: HTMLElement[] = []
    try {
      const xpathResult = doc.evaluate(
        query,
        doc,
        null,
        XPathResult.ORDERED_NODE_SNAPSHOT_TYPE,
        null
      )
      for (let i = 0; i < xpathResult.snapshotLength; i++) {
        const node = xpathResult.snapshotItem(i)
        if (node && node.nodeType === Node.ELEMENT_NODE) {
          results.push(node as HTMLElement)
        }
      }
    } catch {
      // ignore invalid xpath
    }
    return results
  }

  private escapeXPathString(value: string): string {
    if (!value.includes("'")) return `'${value}'`
    if (!value.includes('"')) return `"${value}"`
    const parts = value.split("'").map((p) => `'${p}'`)
    return `concat(${parts.join(`,"'",`)})`
  }
}
