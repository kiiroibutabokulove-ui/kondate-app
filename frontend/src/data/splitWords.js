/** 「キャベツ、豚 もやし」のように、読点か空白で区切って書いた言葉を分ける */
export const splitWords = (text) => text.split(/[、,，\s]+/).filter(Boolean)
