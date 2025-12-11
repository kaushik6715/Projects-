import java.io.*;
import java.util.*;

/**
 * SimpleRecommender
 * - Item-based collaborative filtering using cosine similarity
 * - Input: ratings.csv (userId,itemId,rating)
 * - Output: top-N recommendations per user printed to console
 *
 * Deliverable: simple, readable, runnable Java program (no external libs)
 */
public class SimpleRecommender {

    // data structures
    // userId -> (itemId -> rating)
    private Map<Integer, Map<Integer, Double>> userRatings = new HashMap<>();
    // itemId -> (userId -> rating) for quick lookup
    private Map<Integer, Map<Integer, Double>> itemRatings = new HashMap<>();
    // item similarity cache: itemA -> (itemB -> similarity)
    private Map<Integer, Map<Integer, Double>> itemSimilarity = new HashMap<>();

    public static void main(String[] args) throws IOException {
        String ratingsFile = "ratings.csv";
        if (args.length >= 1) ratingsFile = args[0];

        SimpleRecommender rec = new SimpleRecommender();
        rec.loadRatings(ratingsFile);
        rec.computeItemSimilarities();
        int topN = 5;
        if (args.length >= 2) {
            try { topN = Integer.parseInt(args[1]); } catch (Exception ignored) {}
        }
        rec.printTopNForAllUsers(topN);
    }

    // Load CSV: expected lines like: userId,itemId,rating  (header lines starting with # ignored)
    public void loadRatings(String filename) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                int user = Integer.parseInt(parts[0].trim());
                int item = Integer.parseInt(parts[1].trim());
                double rating = Double.parseDouble(parts[2].trim());

                userRatings.computeIfAbsent(user, k -> new HashMap<>()).put(item, rating);
                itemRatings.computeIfAbsent(item, k -> new HashMap<>()).put(user, rating);
            }
        }
        System.out.println("Loaded ratings: users=" + userRatings.size() + ", items=" + itemRatings.size());
    }

    // Compute pairwise item cosine similarities
    public void computeItemSimilarities() {
        List<Integer> items = new ArrayList<>(itemRatings.keySet());
        for (int i = 0; i < items.size(); i++) {
            int a = items.get(i);
            itemSimilarity.putIfAbsent(a, new HashMap<>());
            for (int j = i + 1; j < items.size(); j++) {
                int b = items.get(j);
                double sim = cosineSimilarity(a, b);
                itemSimilarity.get(a).put(b, sim);
                itemSimilarity.computeIfAbsent(b, k -> new HashMap<>()).put(a, sim);
            }
        }
        System.out.println("Computed item-item similarities.");
    }

    // cosine similarity between item a and b using users' ratings as vectors
    private double cosineSimilarity(int a, int b) {
        Map<Integer, Double> ratingsA = itemRatings.getOrDefault(a, Collections.emptyMap());
        Map<Integer, Double> ratingsB = itemRatings.getOrDefault(b, Collections.emptyMap());

        // dot product over common users
        double dot = 0.0;
        for (int user : ratingsA.keySet()) {
            if (ratingsB.containsKey(user)) {
                dot += ratingsA.get(user) * ratingsB.get(user);
            }
        }
        // norms
        double normA = 0.0;
        for (double r : ratingsA.values()) normA += r * r;
        double normB = 0.0;
        for (double r : ratingsB.values()) normB += r * r;
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    // Predict a user's score for a particular candidate item using item-based weighted sum:
    // predicted(u,i) = sum_over_j( sim(i,j) * rating(u,j) ) / sum_over_j(|sim(i,j)|)
    private double predictRating(int user, int candidateItem) {
        Map<Integer, Double> userRated = userRatings.getOrDefault(user, Collections.emptyMap());
        double num = 0.0;
        double den = 0.0;
        for (int ratedItem : userRated.keySet()) {
            double sim = getItemSimilarity(candidateItem, ratedItem);
            double rating = userRated.get(ratedItem);
            num += sim * rating;
            den += Math.abs(sim);
        }
        if (den == 0.0) return 0.0;
        return num / den;
    }

    private double getItemSimilarity(int i, int j) {
        return itemSimilarity.getOrDefault(i, Collections.emptyMap()).getOrDefault(j, 0.0);
    }

    // For each user, compute top-N recommendations (items the user hasn't rated)
    public void printTopNForAllUsers(int topN) {
        for (int user : userRatings.keySet()) {
            System.out.println("\nRecommendations for User " + user + ":");
            // candidate items are all items minus items user already rated
            Set<Integer> candidates = new HashSet<>(itemRatings.keySet());
            candidates.removeAll(userRatings.getOrDefault(user, Collections.emptyMap()).keySet());

            // predict for each candidate
            PriorityQueue<Map.Entry<Integer, Double>> pq = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue)
            );

            for (int item : candidates) {
                double score = predictRating(user, item);
                // keep topN in min-heap
                Map.Entry<Integer, Double> entry = new AbstractMap.SimpleEntry<>(item, score);
                pq.offer(entry);
                if (pq.size() > topN) pq.poll();
            }

            // pop to list in descending order
            List<Map.Entry<Integer, Double>> recs = new ArrayList<>();
            while (!pq.isEmpty()) recs.add(pq.poll());
            Collections.reverse(recs);

            if (recs.isEmpty()) {
                System.out.println("  (no recommendations could be computed)");
            } else {
                int rank = 1;
                for (Map.Entry<Integer, Double> e : recs) {
                    System.out.printf("  %d. Item %d (predicted score: %.3f)%n", rank++, e.getKey(), e.getValue());
                }
            }
        }
    }
}
