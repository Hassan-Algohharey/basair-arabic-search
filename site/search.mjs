// Browser preview of Basair's TEXT mode. The Kotlin library is the reference implementation.
export function key(text) {
  return text.toLowerCase()
    .replace(/[\u064B-\u065F\u0670\u0640]/gu, '')
    .replace(/[أإآٱ]/gu, 'ا')
    .replace(/ى/gu, 'ي')
    .replace(/[٠-٩]/gu, c => String(c.charCodeAt(0) - 0x660))
    .replace(/[۰-۹]/gu, c => String(c.charCodeAt(0) - 0x6F0))
}

export function search(items, query, normalized = true) {
  const transform = normalized ? key : text => text
  const terms = transform(query).trim().split(/[ \t\r\n\f\v]+/).filter(Boolean)
  if (!terms.length) return []
  return items.filter(item => {
    const target = transform(item)
    return terms.every(word => target.includes(word))
  })
}
