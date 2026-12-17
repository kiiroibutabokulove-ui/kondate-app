let lastKey = 0

/** 材料の入力1行分。行を消しても入力がずれないように、行ごとに key を持たせる */
export function newRow(name = '', amount = '') {
  lastKey += 1
  return { key: lastKey, name, amount: amount ?? '' }
}
