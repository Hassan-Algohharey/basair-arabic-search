import test from 'node:test'
import assert from 'node:assert/strict'
import { key, search } from '../site/search.mjs'

const data = ['دَفْتَر أَزْرَق ١٢٠ صفحة', 'دفتر ۸۰ صفحة', 'قلم أزرق']
test('keeps display text and requires all terms in one item', () => {
  assert.deepEqual(search(data, '۱۲۰ دفتر'), [data[0]])
  assert.deepEqual(search(data, 'ازرق'), [data[0], data[2]])
  assert.deepEqual(search(data, 'دفتر 120', false), [])
  assert.deepEqual(search(data, 'دفتر 80'), [data[1]])
  assert.deepEqual(search(data, '  َـ '), [])
  assert.deepEqual(search(data, 'قلم دفتر'), [])
})
test('TEXT mappings are distinct from catalog folding', () => {
  assert.equal(key('أإآٱىـِّ ٠١٢٣٤٥٦٧٨٩ ۰۱۲۳۴۵۶۷۸۹'), 'ااااي 0123456789 0123456789')
  assert.equal(key('مُؤَلِّف CAFÉ'), 'مؤلف café')
})
