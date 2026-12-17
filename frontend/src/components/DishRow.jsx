import CookTime from './CookTime'

/** 料理の一覧の1行分の中身 */
export default function DishRow({ dish }) {
  return (
    <>
      <span className="dish-main">
        <span className="dish-name">{dish.name}</span>
        <span className="dish-tags">
          <span>{dish.categoryName}</span>
          {dish.genres.map((genre) => <span key={genre}>{genre}</span>)}
          {dish.spicy && <span className="tag-spicy">辛い</span>}
          {dish.taste && <span className="tag-mine">変わり種</span>}
          {dish.mine && <span className="tag-mine">うちの料理</span>}
        </span>
        {dish.taste && <span className="dish-taste">{dish.taste}</span>}
      </span>
      <CookTime dish={dish} />
    </>
  )
}
