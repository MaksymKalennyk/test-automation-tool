import { ipcRenderer } from 'electron'

export function getDeepEventTarget<T extends HTMLElement = HTMLElement>(
  event: Event,
  options: { stopIfClosedShadow?: boolean } = {}
): { target: T | null; inClosedShadowRoot: boolean } {
  const { stopIfClosedShadow = false } = options;

  let rawTarget: EventTarget | null = null;

  const anyEvent = event as any;
  if (typeof anyEvent.composedPath === 'function') {
    const path = anyEvent.composedPath() as EventTarget[];
    if (Array.isArray(path) && path.length) {
      rawTarget = path.find((n) => n instanceof HTMLElement) || null;
    }
  }

  if (!rawTarget && event.target instanceof HTMLElement) {
    rawTarget = event.target;
  }

  if (!rawTarget || !(rawTarget instanceof HTMLElement)) {
    return { target: null, inClosedShadowRoot: false };
  }

  const root = rawTarget.getRootNode();
  if (root instanceof ShadowRoot) {
    const host = root.host as HTMLElement;
    const isClosed = !host.shadowRoot;

    if (isClosed) {
      if (stopIfClosedShadow) {
        ipcRenderer.send('shadow-root-closed-message')
      }
      return { target: null, inClosedShadowRoot: true };
    }
  }

  return { target: rawTarget as T, inClosedShadowRoot: false };
}

export function urlToLocatorFileName(url: string): string {
  try {
    const parsedUrl = new URL(url)
    const pathname = parsedUrl.pathname
    const parts = pathname.replace(/^\/|\/$/g, '').split('/')

    if (parts.length === 0 || parts[0] === '') {
      return 'homePage.xml'
    }

    let lastSegment = parts[parts.length - 1]
    const invalidPattern = /[=;:?]/

    for (let i = parts.length - 1; i >= 0; i--) {
      if (!invalidPattern.test(parts[i]) && parts[i].length > 0) {
        lastSegment = parts[i]
        break
      }
    }

    const cleanSegment = lastSegment.replace(/\.[^/.]+$/, '')

    return cleanSegment
      .split(/[-_ ]+/)
      .map((part, i) =>
        i === 0
          ? part.charAt(0).toLowerCase() + part.slice(1)
          : part.charAt(0).toUpperCase() + part.slice(1)
      )
      .join('')
      .concat('.xml')
  } catch (err) {
    console.error(`Invalid URL: ${url}`)
    return 'default.xml'
  }
}

export function getBaseUrlWithPath(url: string): string {
  try {
    const urlObj = new URL(url)
    let baseUrl = urlObj.origin + urlObj.pathname
    if (baseUrl.endsWith('/') && urlObj.pathname !== '/') {
      baseUrl = baseUrl.slice(0, -1)
    }
    return baseUrl
  } catch (error) {
    console.error('Invalid URL:', url)
    return window.location.origin
  }
}
