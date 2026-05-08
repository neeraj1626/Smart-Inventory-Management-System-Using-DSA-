package dsa;

import java.util.ArrayList;
import java.util.List;

public class ProductTrie {

    private final TrieNode root = new TrieNode();

    public void insert(String word) {
        TrieNode curr = root;
        for (char c : word.toLowerCase().toCharArray()) {
            curr = curr.children.computeIfAbsent(c, k -> new TrieNode());
        }
        curr.isEnd = true;
    }

    public List<String> searchPrefix(String prefix) {
        TrieNode curr = root;
        for (char c : prefix.toLowerCase().toCharArray()) {
            if (!curr.children.containsKey(c)) return List.of();
            curr = curr.children.get(c);
        }
        List<String> results = new ArrayList<>();
        dfs(curr, new StringBuilder(prefix.toLowerCase()), results);
        return results;
    }

    private void dfs(TrieNode node, StringBuilder path, List<String> result) {
        if (node.isEnd) result.add(path.toString());
        for (char c : node.children.keySet()) {
            path.append(c);
            dfs(node.children.get(c), path, result);
            path.deleteCharAt(path.length() - 1);
        }
    }
}
