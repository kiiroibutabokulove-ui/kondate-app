/** 目標の範囲（％）。「日本人の食事摂取基準（2025年版）」の1〜49歳 */
export const BALANCE_ITEMS = [
  { key: 'protein', label: 'たんぱく質', min: 13, max: 20 },
  { key: 'fat', label: '脂質', min: 20, max: 30 },
  { key: 'carbohydrate', label: '炭水化物', min: 50, max: 65 },
]

export const LEVEL_WORDS = { LOW: '少なめ', GOOD: 'ちょうどいい', HIGH: '多め' }

/** 「脂質が多め・炭水化物が少なめ」のような、ひとことの説明 */
export function balanceWords(balance) {
  const off = BALANCE_ITEMS.filter(({ key }) => balance[key].level !== 'GOOD')
  if (off.length === 0) return 'バランスよし'
  return off.map(({ key, label }) => `${label}が${LEVEL_WORDS[balance[key].level]}`).join('・')
}
