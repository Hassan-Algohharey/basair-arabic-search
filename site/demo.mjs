import { search } from './search.mjs'

const titles = [
  'دَفْتَر أَزْرَق ١٢٠ صفحة', 'دَفْتَر أَحْمَر ۱۲۰ صفحة',
  'دَفْتَر أَخْضَر ٨٠ صفحة', 'قَلَم أَزْرَق', 'عُلْبَة أَقْلَام ١٢ لونًا'
]
const byId = id => document.getElementById(id)
const input = byId('query')
const modes = [byId('smart'), byId('literal')]
const results = byId('results')
let useBasair = true
let arabic = false

function render() {
  const matches = [search(titles, input.value), search(titles, input.value, false)]
  modes.forEach((button, i) => {
    button.setAttribute('aria-pressed', String(i === (useBasair ? 0 : 1)))
    button.querySelector('b').textContent = matches[i].length
  })
  results.replaceChildren()
  const current = matches[useBasair ? 0 : 1]
  for (const title of current) {
    const li = document.createElement('li')
    li.lang = 'ar'
    li.dir = 'rtl'
    li.textContent = title
    const badge = document.createElement('i')
    badge.dataset.tone = titles.indexOf(title)
    li.prepend(badge)
    results.append(li)
  }
  if (!current.length) {
    const row = document.createElement('li')
    row.className = 'empty'
    row.textContent = !useBasair && matches[0].length
      ? (arabic ? 'مفيش تطابق حرفي. اختار بصائر لمقارنة النتائج.' : 'No literal matches. Switch to Basair to compare.')
      : (arabic ? 'جرّب كلمة من الأمثلة أعلاه.' : 'Try one of the example queries above.')
    results.append(row)
  }
}

input.addEventListener('input', render)
for (const button of document.querySelectorAll('.presets button')) {
  button.onclick = () => {
    input.value = button.textContent
    useBasair = true
    render()
  }
}
modes.forEach((button, i) => { button.onclick = () => { useBasair = i === 0; render() } })

const translations = [...document.querySelectorAll('[data-ar]')].map(node => [node, node.innerHTML])
function setLanguage(ar) {
  arabic = ar
  document.documentElement.lang = ar ? 'ar' : 'en'
  document.documentElement.dir = ar ? 'rtl' : 'ltr'
  for (const [node, english] of translations) {
    if (ar) node.textContent = node.dataset.ar
    else node.innerHTML = english
  }
  byId('docs').href = 'https://github.com/Hassan-Algohharey/basair-arabic-search/blob/main/README' + (ar ? '.ar' : '') + '.md'
  render()
}
byId('language').onclick = () => {
  setLanguage(!arabic)
  const url = new URL(location.href)
  url.searchParams.set('lang', arabic ? 'ar' : 'en')
  history.replaceState(null, '', url)
}
for (const button of document.querySelectorAll('.copy')) {
  button.onclick = async () => {
    const code = button.closest('.snippet').querySelector('code')
    try {
      await navigator.clipboard.writeText(code.textContent)
      button.textContent = arabic ? 'تم النسخ' : 'Copied'
    } catch {
      const range = document.createRange()
      range.selectNodeContents(code)
      window.getSelection().removeAllRanges()
      window.getSelection().addRange(range)
      button.textContent = arabic ? 'انسخ النص المحدد' : 'Copy selection'
    }
    setTimeout(() => { button.textContent = arabic ? 'نسخ' : 'Copy' }, 1800)
  }
}
setLanguage(new URL(location.href).searchParams.get('lang') === 'ar')
