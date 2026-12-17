package com.example.kondate.dto;

import java.util.List;

/** 苦手な食材を書いた時に、何が外れるか。 */
public record DislikedCheck(List<Match> matches, int excludedDishes, int allDishes) {

	/** 書いた言葉と、当たった材料。1つも無ければ ingredients は空。 */
	public record Match(String word, List<String> ingredients) {
	}
}
