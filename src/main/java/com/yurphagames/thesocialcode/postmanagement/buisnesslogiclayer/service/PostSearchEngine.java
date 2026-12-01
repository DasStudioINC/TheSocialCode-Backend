package com.yurphagames.thesocialcode.postmanagement.buisnesslogiclayer.service;

import com.yurphagames.thesocialcode.postmanagement.domainlayer.Post;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class PostSearchEngine {
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but",
            "on", "in", "at", "to", "for", "of",
            "by", "with", "from", "is", "are", "was",
            "were", "be", "this", "that", "it"
    );

    public List<Post> search(List<Post> posts, String searchQuery) {

        if (searchQuery == null || searchQuery.isBlank()) {
            return new ArrayList<>(posts);
        }

        String normalizedQuery = normalize(searchQuery);

        List<String> queryWords = tokenize(normalizedQuery);

        if (queryWords.isEmpty()) {
            return new ArrayList<>();
        }

        List<ScoredPost> results = new ArrayList<>();

        for (Post post : posts) {

            String title = normalize(post.getPostData().getPostName());
            String description = normalize(post.getPostData().getDescription());
            String userHandle = normalize(post.getUserHandle());

            String originalFilename = "";

            if (post.getPostDirectories() != null &&
                    post.getPostDirectories().getPostPath() != null) {

                String path = post.getPostDirectories().getPostPath()
                        .replace("\\", "/");

                originalFilename = normalize(
                        path.substring(path.lastIndexOf("/") + 1)
                );
            }

            int score = calculateScore(
                    normalizedQuery,
                    queryWords,
                    title,
                    description,
                    userHandle,
                    originalFilename
            );

            if (score > 0) {
                results.add(new ScoredPost(post, score));
            }
        }

        results.sort(
                Comparator.comparingInt(ScoredPost::score).reversed()
        );

        return results.stream()
                .map(ScoredPost::post)
                .toList();
    }

    private int calculateScore(
            String query,
            List<String> queryWords,
            String title,
            String description,
            String userHandle,
            String filename
    ) {

        int score = 0;

        if (title.equals(query)) {
            score += 150;
        }

        if (filename.equals(query)) {
            score += 125;
        }

        if (userHandle.equals(query)) {
            score += 100;
        }

        if (title.contains(query)) {
            score += 75;
        }

        if (description.contains(query)) {
            score += 35;
        }

        if (filename.contains(query)) {
            score += 50;
        }

        if (userHandle.contains(query)) {
            score += 40;
        }

        List<String> titleWords = tokenize(title);
        List<String> descriptionWords = tokenize(description);
        List<String> handleWords = tokenize(userHandle);
        List<String> filenameWords = tokenize(filename);

        for (String word : queryWords) {

            int bestMatch = 0;

            bestMatch = Math.max(
                    bestMatch,
                    getWordMatchScore(word, titleWords, 20)
            );

            bestMatch = Math.max(
                    bestMatch,
                    getWordMatchScore(word, filenameWords, 16)
            );

            bestMatch = Math.max(
                    bestMatch,
                    getWordMatchScore(word, handleWords, 18)
            );

            bestMatch = Math.max(
                    bestMatch,
                    getWordMatchScore(word, descriptionWords, 6)
            );

            score += bestMatch;
        }

        return score;
    }

    private int getWordMatchScore(
            String queryWord,
            List<String> targetWords,
            int baseScore
    ) {

        int bestScore = 0;

        for (String targetWord : targetWords) {

            if (queryWord.equals(targetWord)) {
                bestScore = Math.max(bestScore, baseScore);
                continue;
            }

            if (targetWord.startsWith(queryWord) ||
                    queryWord.startsWith(targetWord)) {

                bestScore = Math.max(bestScore, baseScore / 2);
                continue;
            }

            int distance = levenshteinDistance(queryWord, targetWord);

            if (distance == 1) {
                bestScore = Math.max(bestScore, baseScore / 2);
            } else if (distance == 2 &&
                    Math.min(queryWord.length(), targetWord.length()) >= 5) {

                bestScore = Math.max(bestScore, baseScore / 4);
            }
        }

        return bestScore;
    }

    private int levenshteinDistance(String first, String second) {

        int[][] distances = new int[first.length() + 1][second.length() + 1];

        for (int i = 0; i <= first.length(); i++) {
            distances[i][0] = i;
        }

        for (int j = 0; j <= second.length(); j++) {
            distances[0][j] = j;
        }

        for (int i = 1; i <= first.length(); i++) {
            for (int j = 1; j <= second.length(); j++) {

                int cost = first.charAt(i - 1) == second.charAt(j - 1)
                        ? 0 : 1;

                distances[i][j] = Math.min(
                        Math.min(
                                distances[i - 1][j] + 1,
                                distances[i][j - 1] + 1
                        ),
                        distances[i - 1][j - 1] + cost
                );
            }
        }

        return distances[first.length()][second.length()];
    }

    private List<String> tokenize(String text) {

        List<String> words = new ArrayList<>();

        for (String word : text.split("\\s+")) {

            if (!word.isBlank() && !STOP_WORDS.contains(word)) {
                words.add(word);
            }
        }

        return words;
    }

    private String normalize(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        String normalized = Normalizer.normalize(
                text.toLowerCase(),
                Normalizer.Form.NFD
        );

        normalized = normalized.replaceAll("\\p{M}", "");

        return NON_ALPHANUMERIC.matcher(normalized)
                .replaceAll(" ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    private record ScoredPost(Post post, int score) {
    }
}
