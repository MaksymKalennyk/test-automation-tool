import { ipcRenderer } from 'electron'

type TargetSelectorCallback = (e: TargetSelector['e'], win: Window) => void

const BANNER_AUTO_DISMISS_MS = 4000

export default class TargetSelector {
  private static readonly THEME = {
    dark: {
      primary: '#FD8300',
      bg: '#1E1F22',
      text: '#E6E1E5',
      overlay: 'rgba(30, 31, 34, 0.4)',
      title: '#9CB4D7',
      boldTextColor: '#FFFFFF'
    },
    light: {
      primary: '#3376CB',
      bg: '#F8F9FB',
      text: '#1C1B1F',
      overlay: 'rgba(255, 255, 255, 0.4)',
      title: '#5D80B3',
      boldTextColor: '#000000'
    },
  }

  // @ts-expect-error
  banner: HTMLDivElement
  callback: TargetSelectorCallback
  cleanupCallback?: () => void
  div: HTMLDivElement
  e: HTMLElement | null
  // @ts-expect-error
  header: HTMLDivElement | null
  r: null | DOMRect
  win: Window

  constructor(callback: TargetSelectorCallback, cleanupCallback?: () => void) {
    this.callback = callback
    this.cleanupCallback = cleanupCallback
    this.win = window

    const doc = this.win.document

    const div = doc.createElement('div')
    div.setAttribute('id', 'testlum-selection-highlighter')
    div.setAttribute('style', 'display: none;')
    doc.body.insertBefore(div, doc.body.firstChild)
    this.div = div

    this.e = null
    this.r = null

    if (window === window.top) {
      this.showBanner(doc)
    }

    doc.addEventListener('mousemove', this, true)
    doc.addEventListener('click', this, true)
    doc.addEventListener('mouseout', this, true)
  }

  private getActiveTheme() {
    const isDarkMode =
      window.matchMedia &&
      window.matchMedia('(prefers-color-scheme: dark)').matches
    return isDarkMode ? TargetSelector.THEME.dark : TargetSelector.THEME.light
  }

  cleanup() {
    try {
      if (this.banner) {
        this.banner.style.opacity = '0'
        setTimeout(() => {
          if (this.banner) {
            const host = this.banner.getRootNode() as ShadowRoot
            if (host?.host?.parentNode) {
              host.host.parentNode.removeChild(host.host)
            }
          }
        }, 300)
      }
      if (this.div) {
        if (this.div.parentNode) {
          this.div.parentNode.removeChild(this.div)
        }
        // @ts-expect-error
        this.div = null
      }
      if (this.win) {
        const doc = this.win.document
        doc.removeEventListener('mousemove', this, true)
        doc.removeEventListener('click', this, true)
        doc.removeEventListener('mouseout', this, true)
      }
    } catch (e) {
      if (e !== "TypeError: can't access dead object") {
        throw e
      }
    }
    // @ts-expect-error
    this.win = null
    if (this.cleanupCallback) {
      this.cleanupCallback()
    }
  }

  handleEvent(evt: MouseEvent) {
    switch (evt.type) {
      case 'mousemove':
        this.highlight(
          // @ts-expect-error
          evt.target.ownerDocument,
          evt.clientX,
          evt.clientY
        )
        break
      case 'click':
        evt.preventDefault()
        evt.stopPropagation()
        if (evt.button === 0 && this.e && this.callback) {
          try {
            this.callback(this.e, this.win as Window)
          } catch (e) {
            console.error('Failed to select element', e)
          }
        }
        this.cleanup()
        break
      case 'mouseout':
        this.removeHighlight()
        this.e = null
        break
    }
  }

  highlight(doc: Document, x: number, y: number) {
    if (doc) {
      const e = doc.elementFromPoint(x, y)
      if (e && e.tagName === 'IFRAME') {
        this.removeHighlight()
        this.e = null
      } else if (e && e !== this.e) {
        this.highlightElement(e as HTMLElement)
      }
    }
  }

  highlightElement(element: HTMLElement) {
    if (element && element !== this.e && element !== this.banner) {
      this.e = element
    } else {
      return
    }

    const r = element.getBoundingClientRect()
    const or = this.r
    if (r.left >= 0 && r.top >= 0 && r.width > 0 && r.height > 0) {
      if (
        or &&
        r.top === or.top &&
        r.left === or.left &&
        r.width === or.width &&
        r.height === or.height
      ) {
        return
      }
      this.r = r

      const theme = this.getActiveTheme()

      const style = `
        pointer-events: none; 
        position: absolute; 
        background-color: ${theme.primary}26; /* 15% opacity */
        border: 2px solid ${theme.primary}; 
        box-shadow: 0 0 12px ${theme.primary}66; /* 40% opacity */
        border-radius: 4px;
        z-index: 2147483646;
        transition: all 0.1s ease-out;
      `
      const pos = `top:${r.top + this.win.scrollY}px; left:${
        r.left + this.win.scrollX
      }px; width:${r.width}px; height:${r.height}px;`
      this.div.setAttribute('style', style + pos)
    } else if (or) {
      this.div.setAttribute('style', 'display: none;')
    }
  }

  removeHighlight() {
    this.div.setAttribute('style', 'display: none;')
  }

  showBanner(doc: Document) {
    const theme = this.getActiveTheme()
    const commandName = ipcRenderer.sendSync('get-select-element-command-name')

    const shadowHost = doc.createElement('div')
    shadowHost.setAttribute('id', 'testlum-recording-hint-container')
    shadowHost.setAttribute('style', 'all: initial; position: fixed; top: 0; left: 0; z-index: 2147483647;')
    const shadow = shadowHost.attachShadow({ mode: 'open' })

    this.banner = doc.createElement('div')
    this.banner.setAttribute(
      'style',
      `
        position: fixed;
        top: 0; left: 0; bottom: 0; right: 0;
        background: ${theme.overlay};
        backdrop-filter: blur(6px);
        -webkit-backdrop-filter: blur(6px);
        z-index: 2147483647;
        pointer-events: none;
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.4s cubic-bezier(0.4, 0, 0.2, 1);
        font-family: "Inter", "Segoe UI", Roboto, sans-serif;
      `
    )

    const messageContainer = doc.createElement('div')
    messageContainer.setAttribute(
      'style',
      `
        display: flex;
        align-items: center;
        gap: 20px;
        padding: 12px;
        background: ${theme.bg};
        color: ${theme.text};
        border-radius: 12px;
        border: 1px solid ${theme.bg};
        box-shadow: 0 20px 50px rgba(0, 0, 0, 0.3);
        transform: translateY(-20px);
        transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.4s ease;
      `
    )

    const iconSvg = `
      <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M9 15H11V9H9V15ZM10.713 6.713C10.9043 6.521 11 6.28333 11 6C11 5.71667 10.904 5.47933 10.712 5.288C10.52 5.09667 10.2827 5.00067 10 5C9.71733 4.99933 9.48 5.09533 9.288 5.288C9.096 5.48067 9 5.718 9 6C9 6.282 9.096 6.51967 9.288 6.713C9.48 6.90633 9.71733 7.002 10 7C10.2827 6.998 10.5203 6.902 10.713 6.712M10 20C8.61667 20 7.31667 19.7373 6.1 19.212C4.88334 18.6867 3.825 17.9743 2.925 17.075C2.025 16.1757 1.31267 15.1173 0.788001 13.9C0.263335 12.6827 0.000667933 11.3827 1.26582e-06 10C-0.000665401 8.61733 0.262001 7.31733 0.788001 6.1C1.314 4.88267 2.02633 3.82433 2.925 2.925C3.82367 2.02567 4.882 1.31333 6.1 0.788C7.318 0.262667 8.618 0 10 0C11.382 0 12.682 0.262667 13.9 0.788C15.118 1.31333 16.1763 2.02567 17.075 2.925C17.9737 3.82433 18.6863 4.88267 19.213 6.1C19.7397 7.31733 20.002 8.61733 20 10C19.998 11.3827 19.7353 12.6827 19.212 13.9C18.6887 15.1173 17.9763 16.1757 17.075 17.075C16.1737 17.9743 15.1153 18.687 13.9 19.213C12.6847 19.739 11.3847 20.0013 10 20Z"
        fill="${theme.primary}"/>
      </svg>
    `

    messageContainer.innerHTML = `
      ${iconSvg}
      <div style="display: flex; flex-direction: column; align-items: flex-start;">
        <span style="font-size: 11px; font-weight: 900; color: ${theme.title}; text-transform: uppercase; letter-spacing: 0; margin-bottom: 4px;">
          Recorder Action
        </span>
        <span style="font-size: 14px; font-weight: 100; letter-spacing: 0; color: ${theme.text};">
          Click on element to record <b style="font-weight: 900; color: ${theme.boldTextColor}">${commandName}</b>
        </span>
      </div>
    `

    this.banner.appendChild(messageContainer)
    shadow.appendChild(this.banner)
    doc.body.appendChild(shadowHost)

    requestAnimationFrame(() => {
      this.banner.style.opacity = '1'
      messageContainer.style.transform = 'translateY(0)'
    })

    let dismissed = false
    const fadeOut = () => {
      if (dismissed) return
      dismissed = true
      doc.removeEventListener('mousemove', fadeOut, true)
      messageContainer.style.opacity = '0'
      messageContainer.style.transform = 'translateY(10px)'
      this.banner.style.opacity = '0'
      setTimeout(() => {
        if (shadowHost.parentNode) {
          shadowHost.parentNode.removeChild(shadowHost)
        }
      }, 400)
    }

    setTimeout(() => {
      doc.addEventListener('mousemove', fadeOut, true)
    }, 600)
    setTimeout(fadeOut, BANNER_AUTO_DISMISS_MS)
  }
}
