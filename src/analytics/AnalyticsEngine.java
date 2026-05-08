package analytics;

import java.util.*;

public class AnalyticsEngine {

    // Sliding Window Sum
    public List<Integer> weeklyTrend(List<Integer> sales, int k) {
        List<Integer> trend = new ArrayList<>();
        int windowSum = 0;

        for (int i = 0; i < sales.size(); i++) {
            windowSum += sales.get(i);
            if (i >= k) windowSum -= sales.get(i - k);
            if (i >= k - 1) trend.add(windowSum);
        }
        return trend;
    }

    // Sorting
    public List<String> topProducts(Map<String, Integer> sales) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(sales.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());

        List<String> result = new ArrayList<>();
        for (var e : list) result.add(e.getKey());
        return result;
    }
}
