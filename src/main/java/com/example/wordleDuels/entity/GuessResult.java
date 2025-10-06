package com.example.wordleDuels.entity;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GuessResult {
	private static final LetterResultColour[] CORRECT_RES_CONST = { LetterResultColour.GREEN, LetterResultColour.GREEN,
			LetterResultColour.GREEN, LetterResultColour.GREEN, LetterResultColour.GREEN };

	private GuessResultType resultType;
	private String guess;
	private LetterResultColour[] result;

	public GuessResult() {
	}

	public GuessResult(GuessResultType resultType) {
		this.resultType = resultType;
		
	}

	public GuessResult(String word, String answer) {
		this.guess = word;
		this.result = calculateResult(answer);
		this.resultType = Arrays.equals(result, CORRECT_RES_CONST) ? GuessResultType.CORRECT
				: GuessResultType.INCORRECT;
	}

	public GuessResultType getResultType() {
		return resultType;
	}

	public void setResultType(GuessResultType resultType) {
		this.resultType = resultType;
	}

	public LetterResultColour[] getResult() {
		return result;
	}

	public void setResult(LetterResultColour[] result) {
		this.result = result;
	}

	public void setGuess(String guess) {
		this.guess = guess;
	}

	public String getGuess() {
		return this.guess;
	}

	public LetterResultColour[] calculateResult(String answer) {
		int n = guess.length();
		LetterResultColour[] res = new LetterResultColour[n];

		Set<Character> letters = new HashSet<>();
		for (char c : answer.toCharArray()) {
			letters.add(c);
		}
		char[] wordArr = guess.toCharArray();
		char[] answerArr = answer.toCharArray();
		for (int i = 0; i < n; i++) {
			if (letters.contains(wordArr[i])) {
				if (wordArr[i] == answerArr[i]) {
					res[i] = LetterResultColour.GREEN;
				} else {
					res[i] = LetterResultColour.YELLOW;
				}
			} else {
				res[i] = LetterResultColour.GREY;
			}
		}

		return res;
	}
}
