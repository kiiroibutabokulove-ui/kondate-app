/** 買い物リストの1行。行のどこを押しても印が付く */
export default function ShoppingItem({ item, onCheck, showSingleUse }) {
  return (
    <li className={item.bought ? 'bought' : undefined}>
      <label>
        <input type="checkbox" checked={item.bought} onChange={(e) => onCheck(item, e.target.checked)} />
        <span className="shop-name">
          <b>{item.name}</b>
          <span className="shop-dishes">
            {item.dishNames.join('、')}
            {showSingleUse && item.dishNames.length === 1 && '（この1品だけ）'}
          </span>
          {item.partlyBought && !item.bought && <span className="shop-more">献立を変えたので、足りない分だけ出しています</span>}
        </span>
        <span className="shop-amount">{item.amount}</span>
      </label>
    </li>
  )
}
