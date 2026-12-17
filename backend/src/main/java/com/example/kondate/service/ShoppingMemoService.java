package com.example.kondate.service;

import com.example.kondate.dto.MemoResponse;
import com.example.kondate.entity.ShoppingMemo;
import com.example.kondate.entity.User;
import com.example.kondate.repository.ShoppingMemoRepository;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 買い物メモ。 */
@Service
@Transactional
public class ShoppingMemoService {

	private static final int MAX_MEMOS = 50;
	private static final int MAX_LENGTH = 50;

	private final ShoppingMemoRepository memos;

	public ShoppingMemoService(ShoppingMemoRepository memos) {
		this.memos = memos;
	}

	@Transactional(readOnly = true)
	public List<MemoResponse> find(User user) {
		return memos.findByUserOrderById(user).stream().map(MemoResponse::from).toList();
	}

	/** 「洗剤、牛乳」のように書かれた物を、1つずつに分けて足す。 */
	public List<MemoResponse> add(User user, String text) {
		List<String> names = Stream.of(text.split("[、,，]")).map(String::strip).filter(name -> !name.isEmpty())
				.distinct().toList();
		if (names.isEmpty()) {
			throw new BadInputException("買う物を入力してください");
		}
		if (names.stream().anyMatch(name -> name.length() > MAX_LENGTH)) {
			throw new BadInputException("1つの名前は" + MAX_LENGTH + "文字以内にしてください");
		}

		List<ShoppingMemo> current = memos.findByUserOrderById(user);
		int count = current.size();
		for (String name : names) {
			var same = current.stream().filter(memo -> memo.getName().equals(name)).findFirst();
			if (same.isPresent()) {
				same.get().setBought(false); // 前に買った物をまた書いたら、買う物に戻す
				continue;
			}
			if (++count > MAX_MEMOS) {
				throw new BadInputException("メモは" + MAX_MEMOS + "個までです。買った物を消してから足してください");
			}
			memos.save(new ShoppingMemo(user, name));
		}
		return find(user);
	}

	public void check(User user, Long id, boolean bought) {
		memos.findByIdAndUser(id, user).orElseThrow(() -> new NotFoundException("このメモは見つかりません")).setBought(bought);
	}

	/** 買った印の付いたメモを、まとめて消す。 */
	public List<MemoResponse> removeBought(User user) {
		memos.deleteByUserAndBoughtTrue(user);
		return find(user);
	}
}
