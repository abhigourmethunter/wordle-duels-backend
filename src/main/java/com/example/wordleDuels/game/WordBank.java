package com.example.wordleDuels.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class WordBank {

    private static final String GUESSES_FILE = "src/main/resources/guesses.txt";
    private static final String ANSWERS_FILE = "src/main/resources/answers.txt";

    private final Set<String> validGuesses;
    private final List<String> validAnswers;

    public WordBank() throws IOException {
        this.validGuesses = new HashSet<>(Files.readAllLines(Paths.get(GUESSES_FILE)));
        this.validAnswers = new ArrayList<>(Files.readAllLines(Paths.get(ANSWERS_FILE)));
    }

    public boolean isValidGuess(String word) {
        return validGuesses.contains(word.toLowerCase());
    }

    public String getRandomAnswer() {
        Random rand = new Random();
        return validAnswers.get(rand.nextInt(validAnswers.size()));
    }
}

