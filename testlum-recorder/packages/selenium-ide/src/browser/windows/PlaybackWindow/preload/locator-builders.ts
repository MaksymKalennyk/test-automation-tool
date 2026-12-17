/*
 * Copyright 2005 Shinya Kasatani
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import { parse_locator, isVisible } from './utils'
import { isPaintable } from './visual-proxy'
import finder from '@medv/finder'
import { ipcRenderer } from 'electron'

const findElement = require('./third-party/find-element')

type LocatorFunction = (e: HTMLElement, ctx?: any) => string | null

export default class LocatorBuilders {
  constructor(window: Window) {
    this.window = window
  }

  listenForChanges() {
    this.setLocatorsOrderFromState()
    this.window.sideAPI.recorder.onLocatorOrderChanged.addListener(
      LocatorBuilders.setPreferredOrder
    )
  }

  window: Window
  detach() {}
  static readonly CONTROL_SELECTOR = 'input, select, textarea, button, a'
  static order: string[] = []
  static builderMap: Record<string, LocatorFunction> = {}
  static _preferredOrder: string[] = []

  async setLocatorsOrderFromState() {
    const orderedLocators = await this.window.sideAPI.recorder.getLocatorOrder()
    LocatorBuilders.setPreferredOrder(orderedLocators)
  }

  buildWith(name: string, e: HTMLElement, opt_contextNode?: any) {
    return LocatorBuilders.builderMap[name].call(this, e, opt_contextNode)
  }

  elementEquals(_name: string, e: HTMLElement, locator: string) {
    let fe = this.findElement(locator)
    //TODO: add match function to the ui locator builder, note the inverted parameters
    return (
      e == fe
      // || (LocatorBuilders.builderMap[name] &&
      //   LocatorBuilders.builderMap[name].match &&
      //   LocatorBuilders.builderMap[name].match(e, fe))
    )
  }

  build(e: HTMLElement) {
    let locators = this.buildAll(e)
    if (locators.length > 0) {
      return locators[0][0]
    } else {
      return 'LOCATOR_DETECTION_FAILED'
    }
  }

  buildAll(el: HTMLElement): [string, string][] {
    let locators: [string, string][] = []
    const initialElement = el

    const tryBuildFor = (candidate: HTMLElement): [string, string][] => {
      const result: [string, string][] = []
      for (let i = 0; i < LocatorBuilders.order.length; i++) {
        const finderName = LocatorBuilders.order[i]
        try {
          const built = this.buildWith(finderName, candidate)
          if (built) {
            const loc = String(built)
            if (this.isUniqueLocator(loc, candidate)) {
              result.push([loc, finderName])
            }
          }
        } catch (e) {}
      }
      return result
    }

    locators = tryBuildFor(initialElement)

    if (locators.length === 0) {
      let root = document.body
      let loopEl: HTMLElement | null = el
      while (loopEl && loopEl != root) {
        if (isVisible(loopEl)) {
          el = loopEl
          break
        } else {
          loopEl = loopEl.parentElement
        }
      }
      locators = tryBuildFor(el)
    }

    if (locators.length === 0) {
      try {
        this.buildFallbackLocators(initialElement, locators);
      } catch (e) {
        console.error('Failed to build fallback locators', e)
      }
      if (locators.length === 0) {
        this.addLocator(
          locators,
          this.buildXPathPosition(initialElement),
          'xpath:position'
        )
      }
    }

    locators = this.filterStructuralCss(locators)

    let readableNameRaw: string
    try {
      readableNameRaw = this.extractReadableName(initialElement)
    } catch (e) {
      console.error('Failed to extract readable name', e)
      readableNameRaw = initialElement.tagName
        ? initialElement.tagName.toLowerCase()
        : 'element'
    }
    const readableName = this.shortenLocatorId(readableNameRaw, 40);
    locators.push(['readableName', readableName])
    console.log(`----- locators ${locators}`)
    if (locators.length === 1) {
      ipcRenderer.send('no-valid-locators-found')
    }
    return locators
  }

  private buildFallbackLocators(
    initialElement: HTMLElement,
    locators: [string, string][]
  ): void {
    const el = initialElement
    const tag = el.tagName ? el.tagName.toLowerCase() : 'element'

    this.addLocator(locators, this.buildIdLocator(el), 'id', el)

    const nameAttr = el.getAttribute('name')
    if (nameAttr) {
      this.addLocator(locators, `name=${nameAttr}`, 'name', el)
      this.addLocator(
        locators,
        `css=${tag}[name="${this.cssEscape(nameAttr)}"]`,
        'css:name-attr',
        el
      )
    }

    this.addDataTestLocators(el, locators, el)

    const ariaLabel = el.getAttribute('aria-label')
    if (ariaLabel) {
      this.addLocator(
        locators,
        `css=[aria-label="${this.cssEscape(ariaLabel)}"]`,
        'css:aria-label',
        el
      )
    }

    const placeholder = el.getAttribute('placeholder')
    if (placeholder) {
      this.addLocator(
        locators,
        `css=[placeholder="${this.cssEscape(placeholder)}"]`,
        'css:placeholder',
        el
      )
    }

    this.addClassLocators(el, tag, locators, el)

    this.addLocator(
      locators,
      this.buildXPathInnerText(el),
      'xpath:innerText',
      el
    )

    // text + positional index: more readable than full path XPath, unique by construction
    if (locators.length === 0) {
      this.addLocator(locators, this.buildXPathTextWithIndex(el), 'xpath:text+index')
    }

    // xpath:position is the unconditional last resort — always unique by construction
    if (locators.length === 0) {
      this.addLocator(locators, this.buildXPathPosition(el), 'xpath:position')
    }
  }

  private addDataTestLocators(
    el: HTMLElement,
    locators: [string, string][],
    uniqueEl?: HTMLElement
  ): void {
    const dataTestAttrs = ['data-test-id', 'data-test', 'data-testid', 'data-qa']

    for (const attr of dataTestAttrs) {
      const v = el.getAttribute(attr)
      if (v) {
        this.addLocator(
          locators,
          `css=[${attr}="${this.cssEscape(v)}"]`,
          `css:${attr}`,
          uniqueEl
        )
      }
    }
  }

  private addClassLocators(
    el: HTMLElement,
    tag: string,
    locators: [string, string][],
    uniqueEl?: HTMLElement
  ): void {
    const classNameLocator = this.buildClassLocator(el)
    if (classNameLocator) {
      this.addLocator(locators, classNameLocator, 'css:class', uniqueEl)

      const rawClass = this.getClassNameSafe(el).trim()
      if (rawClass) {
        const cls = rawClass.split(/\s+/).filter(Boolean).join('.')
        if (cls) {
          this.addLocator(
            locators,
            `css=${tag}.${this.cssEscape(cls)}`,
            'css:tag+class',
            uniqueEl
          )
        }
      }
    }
  }

  private addLocator(
    locators: [string, string][],
    loc: string | null | undefined,
    strategy: string,
    el?: HTMLElement
  ): void {
    if (!loc || loc.length === 0) return
    if (el && !this.isUniqueLocator(loc, el)) return
    locators.push([loc, strategy])
  }

  private cssEscape(value: string): string {
    const globalCss = (window as any).CSS;
    if (globalCss && typeof globalCss.escape === 'function') {
      return globalCss.escape(value);
    }
    return value.replace(/["\\]/g, '\\$&');
  }

  buildAllMatSelect(el: HTMLElement): [string, string][] {
    const matSelect = (el?.closest?.('mat-select') as HTMLElement | null) ?? el

    const stable = this.buildStableMatSelectLocator(matSelect)
    const readableNameRaw = this.extractReadableName(el)
    const readableName = this.shortenLocatorId(readableNameRaw, 40);

    const all = this.buildAll(matSelect)
    const withoutReadable = all.filter(([loc]) => loc !== 'readableName')

    const rest = withoutReadable
      .filter(([loc]) => this.isCoreSafeLocator(loc))
      .filter(([loc]) => loc !== stable)

    const result: [string, string][] = stable
      ? [[stable, 'css:mat-select:stable'], ...rest]
      : rest
    result.push(['readableName', readableName])

    return result
  }

  private isCoreSafeLocator(locator: string): boolean {
    if (!/^(css|id|xpath)=/.test(locator)) {
      return false
    }
    if (/^(css=#mat-(select|option)-\d+|id=mat-(select|option)-\d+)$/.test(locator)) {
      return false
    }
    if (/^xpath=\(\/\/mat-select\[@id='mat-select-\d+'\]\)\[\d+\]$/.test(locator)) {
      return false
    }
    if (/^xpath=\/\/mat-select\[contains\(\.,'/.test(locator)) {
      return false
    }
    if (/^xpath=\/(html|body)\b/i.test(locator)) {
      return false
    }
    return (locator.match(/\//g) ?? []).length <= 10;
  }

  // Volatile ng-select state classes. While the panel is open (e.g. a multi-
  // select stays open during selection), the element carries these, and the
  // locator finder can latch onto them (`.ng-select-focused` etc.) as the only
  // "unique" selector — which then gets filtered out, leaving no usable locator.
  // They are stripped during locator generation so a stable selector is found.
  private static NG_SELECT_VOLATILE_CLASSES = [
    'ng-select-focused',
    'ng-select-opened',
    'ng-select-bottom',
    'ng-select-top',
    'ng-touched',
    'ng-untouched',
    'ng-pristine',
    'ng-dirty',
    'ng-valid',
    'ng-invalid',
  ]

  private buildAllWithoutVolatileClasses(ngSelect: HTMLElement): [string, string][] {
    const removed = LocatorBuilders.NG_SELECT_VOLATILE_CLASSES.filter((cls) =>
      ngSelect.classList.contains(cls)
    )
    removed.forEach((cls) => ngSelect.classList.remove(cls))
    try {
      return this.buildAll(ngSelect)
    } finally {
      removed.forEach((cls) => ngSelect.classList.add(cls))
    }
  }

  buildAllNgSelect(el: HTMLElement): [string, string][] {
    const ngSelect = (el?.closest?.('ng-select') as HTMLElement | null) ?? el

    const stable = this.buildStableNgSelectLocator(ngSelect)
    const readableNameRaw = this.extractReadableName(ngSelect)
    const readableName = this.shortenLocatorId(readableNameRaw, 40);

    const all = this.buildAllWithoutVolatileClasses(ngSelect)
    const withoutReadable = all.filter(([loc]) => loc !== 'readableName')

    const rest = withoutReadable
      .filter(([loc]) => this.isCoreSafeLocator(loc))
      .filter(([loc]) => !/css=.*\.(ng-touched|ng-untouched|ng-pristine|ng-dirty|ng-valid|ng-invalid|ng-select-focused|ng-select-opened|ng-select-bottom|ng-select-top)/.test(loc))
      .filter(([loc]) => loc !== stable)

    const result: [string, string][] = stable
      ? [[stable, 'css:ng-select:stable'], ...rest]
      : rest
    result.push(['readableName', readableName])

    return result
  }

  private buildStableNgSelectLocator(element: HTMLElement): string | null {
    if (!element || element.tagName?.toLowerCase() !== 'ng-select') {
      return null
    }

    const wrapperWithFormControl = element.closest('[formcontrolname]');
    if (wrapperWithFormControl) {
      const formControlName = wrapperWithFormControl.getAttribute('formcontrolname');
      if (formControlName) {
        if (wrapperWithFormControl === element) {
          return `css=ng-select[formcontrolname="${this.cssEscape(formControlName)}"]`;
        } else {
          const tag = wrapperWithFormControl.tagName.toLowerCase();
          return `css=${tag}[formcontrolname="${this.cssEscape(formControlName)}"] ng-select`;
        }
      }
    }

    const parentSelect = element.closest('.select') || element.parentElement;
    if (parentSelect) {
      const customLabelDiv = parentSelect.querySelector('.select-label');
      if (customLabelDiv) {
        const labelText = Array.from(customLabelDiv.childNodes)
          .filter(node => node.nodeType === Node.TEXT_NODE)
          .map(node => node.textContent)
          .join('')
          .replace(/\s+/g, ' ')
          .trim();

        if (labelText) {
          const lit = this.attributeValue(labelText);
          return `xpath=//div[contains(@class, 'select-label') and contains(normalize-space(text()), ${lit})]/following-sibling::ng-select`;
        }
      }
    }

    const reflectName = element.getAttribute('ng-reflect-name')
    if (reflectName) {
      return `css=ng-select[ng-reflect-name="${this.cssEscape(reflectName)}"]`
    }

    const labelId = element.getAttribute('aria-labelledby')
    if (labelId) {
      const ids = labelId.trim().split(/\s+/).filter(Boolean)
      for (const id of ids) {
        const labelEl = this.window.document.getElementById(id)
        const text = (labelEl?.textContent ?? '').trim()
        if (text) {
          const lit = this.attributeValue(text.replace(/\s+/g, ' ').trim())
          return `xpath=//label[normalize-space(.)=${lit}]/following::ng-select[1]`
        }
      }
    }

    const aria = element.getAttribute('aria-label')
    if (aria) {
      return `css=ng-select[aria-label="${this.cssEscape(aria)}"]`
    }

    const prevSibling = element.previousElementSibling
    if (prevSibling && prevSibling.tagName?.toLowerCase() === 'label' && prevSibling.textContent) {
      const text = this.attributeValue(prevSibling.textContent.replace(/\s+/g, ' ').trim())
      if (text) {
        return `xpath=//label[normalize-space(.)=${text}]/following-sibling::ng-select[1]`
      }
    }

    return null
  }

  private buildStableMatSelectLocator(element: HTMLElement): string | null {
    if (!element || element.tagName?.toLowerCase() !== 'mat-select') {
      return null
    }

    const formControlName = element.getAttribute('formcontrolname')
    if (formControlName) {
      return `css=mat-select[formcontrolname="${CSS.escape(formControlName)}"]`
    }

    const reflectName = element.getAttribute('ng-reflect-name')
    if (reflectName) {
      return `css=mat-select[ng-reflect-name="${CSS.escape(reflectName)}"]`
    }

    const labelledBy = element.getAttribute('aria-labelledby')
    if (labelledBy) {
      const ids = labelledBy.trim().split(/\s+/).filter(Boolean)
      for (const id of ids) {
        const labelEl = this.window.document.getElementById(id)
        const text = (labelEl?.textContent ?? '').trim()
        if (text) {
          const lit = this.attributeValue(text.replace(/\s+/g, ' ').trim())
          return `xpath=//label[normalize-space(.)=${lit}]/following::mat-select[1]`
        }
      }
    }

    const aria = element.getAttribute('aria-label')
    if (aria) {
      return `css=mat-select[aria-label="${CSS.escape(aria)}"]`
    }

    return null
  }

  buildIdLocator(el: HTMLElement): string | null {
    if (el.id) {
      return `id=${el.id}`
    }
    return null
  }

  private shortenLocatorId(s: string, limit: number): string {
    if (s.length <= limit) return s;
    for (let i = limit; i < s.length; i++) {
      const ch = s[i];
      const isDigit = ch >= '0' && ch <= '9';
      const isLetter = ch.toLocaleLowerCase() !== ch.toLocaleUpperCase();
      const isUpper = isLetter && ch === ch.toLocaleUpperCase();
      if (isDigit || isUpper) {
        return s.slice(0, i);
      }
    }
    return s.slice(0, limit);
  }

  private getClassNameSafe(el: Element): string {
    const attr = el.getAttribute('class')
    if (attr != null) return attr
    const raw = (el as any).className
    return typeof raw === 'string' ? raw : ''
  }

  buildClassLocator(el: HTMLElement): string | null {
    const className = this.getClassNameSafe(el).trim()
    if (className.length > 0) {
      return `css=.${className.split(/\s+/).join('.')}`
    }
    return null
  }

  buildXPathPosition(el: HTMLElement): string | null {
    console.log(el)
    let path = ''
    let current = el
    while (current) {
      let currentPath = this.relativeXPathFromParent(current)
      path = currentPath + path
      let locator = '/' + path
      if (el === this.findElement(locator)) {
        return 'xpath=' + locator
      }
      current = current.parentElement as HTMLElement
    }
    return null
  }

  buildXPathInnerText(el: HTMLElement): string | null {
    const text = el.innerText?.trim().replace(/\s+/g, ' ')
    if (!text) return null
    const escaped = this.attributeValue(text)
    return `xpath=//${el.nodeName.toLowerCase()}[normalize-space(.)=${escaped}]`
  }

  buildXPathTextWithIndex(el: HTMLElement): string | null {
    const text = el.innerText?.trim().replace(/\s+/g, ' ')
    if (!text) return null

    const tag = el.nodeName.toLowerCase()
    const escaped = this.attributeValue(text)
    const base = `//${tag}[normalize-space(.)=${escaped}]`

    try {
      const result = this.window.document.evaluate(
        base,
        this.window.document,
        null,
        XPathResult.ORDERED_NODE_SNAPSHOT_TYPE,
        null
      )
      if (result.snapshotLength === 0) return null
      if (result.snapshotLength === 1) return `xpath=${base}`

      for (let i = 0; i < result.snapshotLength; i++) {
        if (result.snapshotItem(i) === el) {
          return `xpath=(${base})[${i + 1}]`
        }
      }
    } catch {
      // invalid xpath or evaluation error
    }
    return null
  }

  extractReadableName(el: HTMLElement): string {
    const MAX_LENGTH = 50

    const isValid = (s: string | null | undefined): s is string =>
      !!s && !/^\[object Object\]$/.test(s.trim());

    const candidates: [string | null | undefined, number][] = [
      [el.getAttribute('aria-label'), 100],
      [el.getAttribute('alt'), 90],
      [this.getSurroundingLabel(el), 85],
      [el.getAttribute('placeholder'), 80],
      [el.textContent, 75],
      [this.getDeepText(el), 70],
      [el.getAttribute('title'), 60],
      [el.getAttribute('name'), 50],
      [el.getAttribute('value'), 45],
      [el.getAttribute('id'), 30],
      [this.getNearbyLabelText(el), 25],
      [this.getFilteredClassNames(el), 20],
    ];

    const skipList = new Set(['button', 'submit', 'click', 'text', 'label']);
    const tagSuffix = this.getTagSuffix(el);

    const validCandidates: { name: string; score: number }[] = [];

    for (const [raw, score] of candidates) {
      if (!isValid(raw)) continue;

      const cleaned = this.cleanLabel(raw);
      const camel = this.toCamelCase(cleaned);

      if (
        camel &&
        !skipList.has(camel.toLowerCase()) &&
        camel.length > 1
      ) {
        validCandidates.push({ name: camel, score });
      }
    }

    validCandidates.sort((a, b) => b.score - a.score);

    const bestFit = validCandidates.find(c => (c.name + tagSuffix).length <= MAX_LENGTH);

    if (bestFit) {
      return `${bestFit.name}${tagSuffix}`;
    } else if (validCandidates.length > 0) {
      return `${validCandidates[0].name}${tagSuffix}`;
    }

    return `${el.tagName.toLowerCase()}Item${this.getNthChildIndex(el)}`;
  }

  buildAllForFrame(frameElement: HTMLIFrameElement | HTMLFrameElement): [string, string][] {
    const htmlElement = frameElement as unknown as HTMLElement;
    const ownerDocument = htmlElement.ownerDocument || this.window.document;
    const tagName = htmlElement.tagName ? htmlElement.tagName.toLowerCase() : 'iframe';

    const generatedLocators: [string, string][] = [];

    if (htmlElement.id) {
      generatedLocators.push([`id=${htmlElement.id}`, `${tagName}:id`]);
    }

    generatedLocators.push(...this.buildStandardAttributeLocators(htmlElement, tagName));

    const dataLocator = this.buildDataAttributeLocator(htmlElement, tagName);
    if (dataLocator) {
      generatedLocators.push(dataLocator);
    }

    generatedLocators.push(...this.buildSrcAttributeLocators(htmlElement, tagName));

    const hierarchyLocator = this.buildHierarchyLocator(htmlElement, tagName);
    if (hierarchyLocator) {
      generatedLocators.push(hierarchyLocator);
    }

    generatedLocators.push([`css=${this.cssPath(htmlElement)}`, `${tagName}:css-path`]);

    generatedLocators.push(...this.buildXPathLocators(htmlElement));

    const validatedLocators: [string, string][] = generatedLocators.filter(([locatorString]) =>
      this.findElement(locatorString, ownerDocument) === htmlElement
    );

    validatedLocators.push([
      'readableName',
      this.shortenLocatorId(this.extractReadableNameForFrame(htmlElement), 40),
    ]);

    return validatedLocators;
  }

  private extractReadableNameForFrame(el: HTMLElement): string {
    const prefer = (attr: 'name' | 'title' | 'id') => {
      const v = el.getAttribute(attr)?.trim()
      return v ? this.toCamelCase(this.cleanLabel(v)) + 'Frame' : null
    }
    return (
      prefer('name') ||
      prefer('title') ||
      prefer('id') ||
      (() => {
        let idx = 1
        const parent = el.parentElement
        if (parent) {
          const same = Array.from(parent.children).filter(n => n.tagName.toLowerCase() === el.tagName.toLowerCase())
          idx = same.indexOf(el) + 1
        }
        return `${el.tagName.toLowerCase()}${idx}`
      })()
    )
  }

  private buildStandardAttributeLocators(htmlElement: HTMLElement, tagName: string): [string, string][] {
    const locators: [string, string][] = [];
    const attributesToScan = ['name', 'title'];

    for (const attributeName of attributesToScan) {
      const attributeValue = htmlElement.getAttribute(attributeName);
      if (attributeValue) {
        locators.push([
          `css=${tagName}[${attributeName}="${this.cssEscapeSwitchToFrame(attributeValue)}"]`,
          `${tagName}:${attributeName}`
        ]);
      }
    }
    return locators;
  }

  private buildDataAttributeLocator(htmlElement: HTMLElement, tagName: string): [string, string] | null {
    const dataset = (htmlElement as any).dataset as DOMStringMap | undefined;
    if (!dataset) return null;

    const [firstDataKey] = Object.keys(dataset);
    if (!firstDataKey) return null;

    const htmlAttributeName = `data-${firstDataKey.replace(/[A-Z]/g, match => `-${match.toLowerCase()}`)}`;
    const dataValue = dataset[firstDataKey]!;

    return [
      dataValue
        ? `css=${tagName}[${htmlAttributeName}="${this.cssEscapeSwitchToFrame(dataValue)}"]`
        : `css=${tagName}[${htmlAttributeName}]`,
      `${tagName}:data-attr`,
    ];
  }

  private buildSrcAttributeLocators(htmlElement: HTMLElement, tagName: string): [string, string][] {
    const locators: [string, string][] = [];
    const rawSrcAttribute = htmlElement.getAttribute('src') || '';

    if (!rawSrcAttribute) return locators;

    locators.push([
      `css=${tagName}[src="${this.cssEscapeSwitchToFrame(rawSrcAttribute)}"]`,
      `${tagName}:src-exact`
    ]);

    const urlParts = this.urlParts(rawSrcAttribute);
    if (urlParts) {
      locators.push([
        `css=${tagName}[src^="${this.cssEscapeSwitchToFrame(urlParts.origin)}"]`,
        `${tagName}:src-origin`
      ]);
      const originAndPath = `${urlParts.origin}${urlParts.pathname}`;
      locators.push([
        `css=${tagName}[src*="${this.cssEscapeSwitchToFrame(originAndPath)}"]`,
        `${tagName}:src-origin+path`
      ]);
    } else {
      const baseSrc = rawSrcAttribute.split('?')[0];
      locators.push([
        `css=${tagName}[src*="${this.cssEscapeSwitchToFrame(baseSrc)}"]`,
        `${tagName}:src-contains`
      ]);
    }

    return locators;
  }

  private buildHierarchyLocator(htmlElement: HTMLElement, tagName: string): [string, string] | null {
    const parentElement = htmlElement.parentElement;
    if (!parentElement) return null;

    const siblingElements = Array.from(parentElement.children).filter(node => node.tagName.toLowerCase() === tagName);
    const elementIndex = siblingElements.indexOf(htmlElement) + 1;

    if (elementIndex > 0) {
      return [
        `css=${this.cssPath(parentElement)} > ${tagName}:nth-of-type(${elementIndex})`,
        `${tagName}:nth-of-type`
      ];
    }
    return null;
  }

  private buildXPathLocators(htmlElement: HTMLElement): [string, string][] {
    const locators: [string, string][] = [];

    const xpathRelativeId = this.buildWith('xpath:idRelative', htmlElement) as string | null;
    if (xpathRelativeId) {
      locators.push([xpathRelativeId, 'xpath:idRelative']);
    }

    const xpathAttributes = this.buildWith('xpath:attributes', htmlElement) as string | null;
    if (xpathAttributes) {
      locators.push([xpathAttributes, 'xpath:attributes']);
    }

    const xpathPosition = this.buildWith('xpath:position', htmlElement) as string | null;
    if (xpathPosition) {
      locators.push([xpathPosition, 'xpath:position']);
    }

    return locators;
  }

  private cssEscapeSwitchToFrame(s: string): string {
    const esc = (window as any).CSS?.escape
    return esc ? esc(s) : s.replace(/["\\]/g, '\\$&')
  }

  private urlParts(u: string) {
    try {
      const url = new URL(u, this.window.location.href)
      return { origin: url.origin, pathname: url.pathname, search: url.search, href: url.href }
    } catch {
      return null
    }
  }

  private cssPath(el: Element): string {
    const doc = el.ownerDocument || this.window.document
    const segments: string[] = []
    let node: Element | null = el
    while (node && node.nodeType === 1 && node !== doc.documentElement) {
      let seg = node.nodeName.toLowerCase()
      const element = node as HTMLElement
      if (element.id) {
        segments.unshift(`${seg}#${this.cssEscape(element.id)}`)
        break
      }
      const cls = this.getClassNameSafe(element).trim()
      if (cls) {
        const first = cls.split(/\s+/).filter(Boolean)[0]
        if (first) seg += `.${this.cssEscape(first)}`
      }
      const parent = node.parentElement
      if (parent) {
        const peers = Array.from(parent.children).filter(n => n.nodeName === node!.nodeName)
        const pos = peers.indexOf(node) + 1
        if (pos > 0) seg += `:nth-of-type(${pos})`
      }
      segments.unshift(seg)
      node = node.parentElement
    }
    return segments.join(' > ')
  }

  cleanLabel(label: string): string {
    return label
      .replace(/[\s\-_,.\\/\"'!@#$%^&*()\[\]{};:<>?=+]+/g, ' ')
      .replace(/[^a-zA-Z0-9 ]/g, '')
      .trim()
  }

  toCamelCase(text: string): string {
    return text
      .toLowerCase()
      .split(' ')
      .filter(Boolean)
      .map((word, index) =>
        index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1)
      )
      .join('')
  }

  getTagSuffix(el: HTMLElement): string {
    const role = el.getAttribute('role')
    if (role) {
      return role.charAt(0).toUpperCase() + role.slice(1)
    }

    const tag = el.tagName.toLowerCase()
    const suffixMap: Record<string, string> = {
      input: 'Input',
      button: 'Button',
      a: 'Link',
      select: 'Select',
      textarea: 'Textarea',
      label: 'Label',
      div: 'Container',
      span: 'Text',
    }
    return suffixMap[tag] || tag.charAt(0).toUpperCase() + tag.slice(1)
  }

  getSurroundingLabel(el: HTMLElement): string | null {
    const id = el.getAttribute('id')
    if (id) {
      const label = document.querySelector(`label[for="${id}"]`)
      if (label?.textContent) return label.textContent
    }

    let parent = el.parentElement
    while (parent) {
      if (parent.tagName.toLowerCase() === 'label') {
        return parent.textContent
      }
      parent = parent.parentElement
    }

    return null
  }

  getNearbyLabelText(el: HTMLElement): string | null {
    let ancestor = el.parentElement
    while (ancestor && ancestor !== el.ownerDocument.body) {
      if (this.holdsOtherControls(ancestor, el)) return null
      if (isPaintable(ancestor)) {
        const text = (ancestor.textContent ?? '').replace(/\s+/g, ' ').trim()
        if (text) return text
      }
      ancestor = ancestor.parentElement
    }
    return null
  }

  private holdsOtherControls(ancestor: Element, el: HTMLElement): boolean {
    const controls = ancestor.querySelectorAll<HTMLElement>(
      LocatorBuilders.CONTROL_SELECTOR
    )
    for (const control of Array.from(controls)) {
      if (control !== el && !el.contains(control)) return true
    }
    return false
  }

  getDeepText(el: HTMLElement): string | null {
    const walker = document.createTreeWalker(el, NodeFilter.SHOW_TEXT, {
      acceptNode: (node) => {
        const text = node.textContent?.trim()
        return text ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_REJECT
      },
    })

    let deepestNode: Node | null = null
    let maxDepth = -1

    function getDepth(node: Node): number {
      let depth = 0
      let parent = node.parentNode
      while (parent && parent !== el) {
        depth++
        parent = parent.parentNode
      }
      return depth
    }

    let currentNode: Node | null
    while ((currentNode = walker.nextNode())) {
      const depth = getDepth(currentNode)
      if (depth > maxDepth) {
        maxDepth = depth
        deepestNode = currentNode
      }
    }

    return deepestNode?.textContent?.trim() || null
  }

  getNthChildIndex(el: HTMLElement): number {
    let index = 1
    let prev = el.previousElementSibling
    while (prev) {
      index++
      prev = prev.previousElementSibling
    }
    return index
  }


  getFilteredClassNames(el: HTMLElement): string {
    return this.getClassNameSafe(el)
      .split(' ')
      .filter(cls =>
        cls.length > 3 &&
        !/^css[-_]/.test(cls) &&
        !/^Mui[-_]/.test(cls) &&
        !/^sc[-_]/.test(cls)
      )
      .join(' ') || ''
  }

  findElement(loc: string, doc?: Document) {
    try {
      const locator = parse_locator(loc)
      return findElement(
        { [locator.type]: locator.string },
        doc || this.window.document
      )
    } catch {
      return null
    }
  }

  private static readonly STRUCTURAL_CSS_STRATEGIES = new Set([
    'css:finder',
    'css:class',
    'css:tag+class',
  ])

  private filterStructuralCss(
    locators: [string, string][]
  ): [string, string][] {
    const hasStableAlternative = locators.some(
      ([, strategy]) =>
        !LocatorBuilders.STRUCTURAL_CSS_STRATEGIES.has(strategy)
    )
    if (!hasStableAlternative) return locators
    return locators.filter(
      ([, strategy]) =>
        !LocatorBuilders.STRUCTURAL_CSS_STRATEGIES.has(strategy)
    )
  }

  isUniqueLocator(locator: string, el: HTMLElement): boolean {
    try {
      const parsed = parse_locator(locator)
      const doc = this.window.document

      switch (parsed.type) {
        case 'css': {
          const matches = doc.querySelectorAll(parsed.string)
          return matches.length === 1 && matches[0] === el
        }
        case 'xpath': {
          const result = doc.evaluate(
            parsed.string,
            doc,
            null,
            XPathResult.ORDERED_NODE_SNAPSHOT_TYPE,
            null
          )
          return result.snapshotLength === 1 && result.snapshotItem(0) === el
        }
        case 'id': {
          return doc.getElementById(parsed.string) === el
        }
        case 'name': {
          const matches = doc.querySelectorAll(
            `[name="${CSS.escape(parsed.string)}"]`
          )
          return matches.length === 1 && matches[0] === el
        }
        case 'linkText': {
          const matching = Array.from(doc.querySelectorAll('a')).filter(
            (a) =>
              a.textContent
                ?.replace(/\xA0/g, ' ')
                .replace(/^\s*(.*?)\s*$/, '$1') === parsed.string
          )
          return matching.length === 1 && matching[0] === el
        }
        default:
          return this.findElement(locator) === el
      }
    } catch {
      return false
    }
  }
  /*
   * Class methods
   */

  // NOTE: for some reasons we does not use this part
  // classObservable(LocatorBuilders);

  static add(name: string, finder: LocatorFunction) {
    this.order.push(name)
    this.builderMap[name] = finder
    this._orderChanged()
  }

  /**
   * Call when the order or preferred order changes
   */
  static _orderChanged() {
    let changed = this._ensureAllPresent(this.order, this._preferredOrder)
    this._sortByRefOrder(this.order, this._preferredOrder)
    if (changed) {
      // NOTE: for some reasons we does not use this part
      // this.notify('preferredOrderChanged', this._preferredOrder);
    }
  }

  /**
   * Set the preferred order of the locator builders
   *
   * @param preferredOrder can be an array or a comma separated string of names
   */
  static setPreferredOrder(preferredOrder: string | string[]) {
    if (typeof preferredOrder === 'string') {
      this._preferredOrder = preferredOrder.split(',')
    } else {
      this._preferredOrder = preferredOrder
    }
    this._orderChanged()
  }

  /**
   * Returns the locator builders preferred order as an array
   */
  getPreferredOrder() {
    return LocatorBuilders._preferredOrder
  }

  /**
   * Sorts arrayToSort in the order of elements in sortOrderReference
   * @param arrayToSort
   * @param sortOrderReference
   */
  static _sortByRefOrder = function (
    arrayToSort: any[],
    sortOrderReference: any[]
  ) {
    let raLen = sortOrderReference.length
    arrayToSort.sort(function (a, b) {
      let ai = sortOrderReference.indexOf(a)
      let bi = sortOrderReference.indexOf(b)
      return (ai > -1 ? ai : raLen) - (bi > -1 ? bi : raLen)
    })
  }

  /**
   * Function to add to the bottom of destArray elements from source array that do not exist in destArray
   * @param sourceArray
   * @param destArray
   */
  static _ensureAllPresent = function (sourceArray: any[], destArray: any[]) {
    let changed = false
    sourceArray.forEach(function (e) {
      if (destArray.indexOf(e) == -1) {
        destArray.push(e)
        changed = true
      }
    })
    return changed
  }

  /*
   * Utility function: Encode XPath attribute value.
   */
  attributeValue(value: string) {
    if (value.indexOf("'") < 0) {
      return "'" + value + "'"
    } else if (value.indexOf('"') < 0) {
      return '"' + value + '"'
    } else {
      let result = 'concat('
      let part = ''
      let didReachEndOfValue = false
      while (!didReachEndOfValue) {
        let apos = value.indexOf("'")
        let quot = value.indexOf('"')
        if (apos < 0) {
          result += "'" + value + "'"
          didReachEndOfValue = true
          break
        } else if (quot < 0) {
          result += '"' + value + '"'
          didReachEndOfValue = true
          break
        } else if (quot < apos) {
          part = value.substring(0, apos)
          result += "'" + part + "'"
          value = value.substring(part.length)
        } else {
          part = value.substring(0, quot)
          result += '"' + part + '"'
          value = value.substring(part.length)
        }
        result += ','
      }
      result += ')'
      return result
    }
  }

  xpathHtmlElement(name: string) {
    if (this.window.document.contentType == 'application/xhtml+xml') {
      // "x:" prefix is required when testing XHTML pages
      return 'x:' + name
    } else {
      return name
    }
  }

  relativeXPathFromParent(current: HTMLElement) {
    let index = this.getNodeNbr(current)
    let currentPath =
      '/' + this.xpathHtmlElement(current.nodeName.toLowerCase())
    if (index > 0) {
      currentPath += '[' + (index + 1) + ']'
    }
    return currentPath
  }

  getNodeNbr(current: HTMLElement) {
    let childNodes = current?.parentNode?.childNodes ?? []
    let total = 0
    let index = -1
    for (let i = 0; i < childNodes.length; i++) {
      let child = childNodes[i]
      if (child.nodeName == current.nodeName) {
        if (child == current) {
          index = total
        }
        total++
      }
    }
    return index
  }

  preciseXPath(xpath: string, e: HTMLElement) {
    //only create more precise xpath if needed
    if (this.findElement(xpath) != e) {
      let result = e.ownerDocument.evaluate(
        xpath,
        e.ownerDocument,
        null,
        XPathResult.ORDERED_NODE_SNAPSHOT_TYPE,
        null
      )
      //skip first element (result:0 xpath index:1)
      for (let i = 0, len = result.snapshotLength; i < len; i++) {
        let newPath = 'xpath=(' + xpath + ')[' + (i + 1) + ']'
        if (this.findElement(newPath) == e) {
          return newPath
        }
      }
    }
    return 'xpath=' + xpath
  }
}
/*
 * ===== builders =====
 */

// order listed dictates priority
// e.g., 1st listed is top priority

LocatorBuilders.add(
  'css:data-test-id',
  function (this: LocatorBuilders, e: HTMLElement) {
    const dataAttributes = ['data-test-id', 'data-test']
    for (let i = 0; i < dataAttributes.length; i++) {
      const attr = dataAttributes[i]
      const value = e.getAttribute(attr)
      if (value) {
        return `css=[${attr}="${value}"]`
      }
    }
    return null
  }
)

LocatorBuilders.add('id', function (this: LocatorBuilders, e: HTMLElement) {
  if (e.id) {
    return 'id=' + e.id
  }
  return null
})

LocatorBuilders.add(
  'linkText',
  function (this: LocatorBuilders, e: HTMLElement) {
    if (e.nodeName == 'A') {
      let text = e.textContent || ''
      if (!text.match(/^\s*$/)) {
        return (
          'linkText=' +
          text.replace(/\xA0/g, ' ').replace(/^\s*(.*?)\s*$/, '$1')
        )
      }
    }
    return null
  }
)

LocatorBuilders.add('name', function (this: LocatorBuilders, _e: HTMLElement) {
  const e = _e as HTMLInputElement
  if (e.name) {
    return 'name=' + e.name
  }
  return null
})

const dataAttributeFromDatasetProperty = (attr: string) =>
  `data-${attr.replace(
    /[A-Z]/g,
    (letter: string) => `-${letter.toLowerCase()}`
  )}`

LocatorBuilders.add(
  'css:data-attr',
  function (this: LocatorBuilders, e: HTMLElement) {
    const dataKeys = Object.keys(e.dataset || {})
    if (dataKeys.length) {
      const attr = dataKeys[0]
      const value = e.dataset[attr]
      const htmlAttr = dataAttributeFromDatasetProperty(attr)
      // Skip boolean-flag or valueless attributes — css=[attr] matches every
      // element carrying that attribute and is never unique enough to use
      if (!value || value === 'true' || value === 'false') return null
      return `css=[${htmlAttr}="${value}"]`
    }
    return null
  }
)

LocatorBuilders.add(
  'css:finder',
  function (this: LocatorBuilders, e: HTMLElement) {
    return 'css=' + finder(e)
  }
)

LocatorBuilders.add(
  'xpath:link',
  function (this: LocatorBuilders, e: HTMLElement) {
    if (e.nodeName == 'A') {
      const text = (e.textContent || '').replace(/\xA0/g, ' ').trim().replace(/\s+/g, ' ')
      if (text) {
        return this.preciseXPath(
          '//' +
            this.xpathHtmlElement('a') +
            '[normalize-space(.)=' +
            this.attributeValue(text) +
            ']',
          e
        )
      }
    }
    return null
  }
)

LocatorBuilders.add('xpath:img', function (this: LocatorBuilders, _e) {
  const e = _e as HTMLImageElement
  if (e.nodeName == 'IMG') {
    if (e.alt != '') {
      return this.preciseXPath(
        '//' +
          this.xpathHtmlElement('img') +
          '[@alt=' +
          this.attributeValue(e.alt) +
          ']',
        e
      )
    } else if (e.title != '') {
      return this.preciseXPath(
        '//' +
          this.xpathHtmlElement('img') +
          '[@title=' +
          this.attributeValue(e.title) +
          ']',
        e
      )
    } else if (e.src != '') {
      return this.preciseXPath(
        '//' +
          this.xpathHtmlElement('img') +
          '[contains(@src,' +
          this.attributeValue(e.src) +
          ')]',
        e
      )
    }
  }
  return null
})

LocatorBuilders.add('xpath:attributes', function (this: LocatorBuilders, e) {
  const PREFERRED_ATTRIBUTES = [
    'id',
    'name',
    'value',
    'type',
    'action',
    'onclick',
  ]
  let i = 0

  const attributesXPath = (
    name: string,
    attNames: string[],
    attributes: Record<string, string>
  ) => {
    let locator = '//' + this.xpathHtmlElement(name) + '['
    for (i = 0; i < attNames.length; i++) {
      if (i > 0) {
        locator += ' and '
      }
      let attName = attNames[i]
      locator += '@' + attName + '=' + this.attributeValue(attributes[attName])
      if (e.textContent && attName == 'type') {
        locator += ' and text()=' + this.attributeValue(e.textContent)
      }
    }
    locator += ']'
    return this.preciseXPath(locator, e)
  }

  if (e.attributes) {
    let atts = e.attributes
    let attsMap: Record<string, string> = {}
    for (i = 0; i < atts.length; i++) {
      let att = atts[i]
      attsMap[att.name] = att.value
    }
    let names = []
    // try preferred attributes
    for (i = 0; i < PREFERRED_ATTRIBUTES.length; i++) {
      let name = PREFERRED_ATTRIBUTES[i]
      if (attsMap[name] != null) {
        names.push(name)
        let locator = attributesXPath(e.nodeName.toLowerCase(), names, attsMap)
        if (e == this.findElement(locator)) {
          return locator
        }
      }
    }
  }
  return null
})

LocatorBuilders.add('xpath:idRelative', function (this: LocatorBuilders, e) {
  let path = ''
  let current = e
  while (current != null) {
    if (current.parentNode != null) {
      path = this.relativeXPathFromParent(current) + path
      const parentNode = current.parentNode as HTMLElement
      if (
        1 == parentNode.nodeType && // ELEMENT_NODE
        parentNode.getAttribute('id')
      ) {
        return this.preciseXPath(
          '//' +
            this.xpathHtmlElement(parentNode.nodeName.toLowerCase()) +
            '[@id=' +
            this.attributeValue(parentNode.getAttribute('id') as string) +
            ']' +
            path,
          e
        )
      }
    } else {
      return null
    }
    current = current.parentNode as HTMLElement
  }
  return null
})

LocatorBuilders.add('xpath:href', function (this: LocatorBuilders, e) {
  if (e.attributes && e.hasAttribute('href')) {
    let href = e.getAttribute('href') as string
    if (href.search(/^http?:\/\//) >= 0) {
      return this.preciseXPath(
        '//' +
          this.xpathHtmlElement('a') +
          '[@href=' +
          this.attributeValue(href) +
          ']',
        e
      )
    } else {
      // use contains(), because in IE getAttribute("href") will return absolute path
      return this.preciseXPath(
        '//' +
          this.xpathHtmlElement('a') +
          '[contains(@href, ' +
          this.attributeValue(href) +
          ')]',
        e
      )
    }
  }
  return null
})

LocatorBuilders.add(
  'xpath:position',
  function (this: LocatorBuilders, e, opt_contextNode) {
    let path = ''
    let current = e
    while (current != null && current != opt_contextNode) {
      let currentPath
      if (current.parentNode != null) {
        currentPath = this.relativeXPathFromParent(current)
      } else {
        currentPath =
          '/' + this.xpathHtmlElement(current.nodeName.toLowerCase())
      }
      path = currentPath + path
      let locator = '/' + path
      if (e == this.findElement(locator)) {
        return 'xpath=' + locator
      }
      current = current.parentNode as HTMLElement
    }
    return null
  }
)

LocatorBuilders.add('xpath:innerText', function (this: LocatorBuilders, el) {
  const text = el.innerText?.trim().replace(/\s+/g, ' ')
  if (!text) return null
  const escaped = this.attributeValue(text)
  return `xpath=//${el.nodeName.toLowerCase()}[normalize-space(.)=${escaped}]`
})

export const singleton = new LocatorBuilders(window)
