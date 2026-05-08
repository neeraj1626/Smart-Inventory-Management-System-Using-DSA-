package dsa;

import java.util.*;

public class SupplierGraph {

    private final Map<String, List<String>> graph = new HashMap<>();

    public void addRelation(String supplier, String product) {
        graph.computeIfAbsent(supplier, k -> new ArrayList<>()).add(product);
    }

    // BFS – find suppliers for a product
    public List<String> findSuppliersBFS(String targetProduct) {
        List<String> result = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        for (String supplier : graph.keySet()) {
            queue.offer(supplier);
            visited.add(supplier);
        }

        while (!queue.isEmpty()) {
            String supplier = queue.poll();
            if (graph.get(supplier).contains(targetProduct)) {
                result.add(supplier);
            }
        }
        return result;
    }

    // DFS – full dependency scan
    public void dfs(String supplier, Set<String> visited) {
        if (visited.contains(supplier)) return;
        visited.add(supplier);

        for (String product : graph.getOrDefault(supplier, List.of())) {
            System.out.println(supplier + " supplies " + product);
        }
    }
}
