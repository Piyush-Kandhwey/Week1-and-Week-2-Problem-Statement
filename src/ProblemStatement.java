// Question-1 Username Availability & Popularity Tracker
import java.util.*;

public class UsernameSystem {
    private Map<String, Long> users = new HashMap<>(); // username -> userId
    private Map<String, Integer> attempts = new HashMap<>(); // username -> count

    public boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);
        return !users.containsKey(username.toLowerCase());
    }

    public List<String> suggest(String username) {
        List<String> suggestions = new ArrayList<>();
        int i = 1;
        while (suggestions.size() < 3) {
            String candidate = username + i++;
            if (!users.containsKey(candidate)) suggestions.add(candidate);
        }
        return suggestions;
    }
}

//Question-2
import java.util.concurrent.*;
        import java.util.concurrent.atomic.AtomicInteger;

public class FlashSale {
    private ConcurrentHashMap<String, AtomicInteger> stock = new ConcurrentHashMap<>();
    private ConcurrentLinkedQueue<String> waitingList = new ConcurrentLinkedQueue<>();

    public String purchase(String prodId, String userId) {
        stock.putIfAbsent(prodId, new AtomicInteger(100));
        AtomicInteger count = stock.get(prodId);

        while (true) {
            int current = count.get();
            if (current <= 0) {
                waitingList.add(userId);
                return "Waitlisted at #" + waitingList.size();
            }
            if (count.compareAndSet(current, current - 1)) return "Success!";
        }
    }
}
//Question-3
public class DNSCache {
    class Entry {
        String ip; long expiry;
        Entry(String ip, long ttl) { this.ip = ip; this.expiry = System.currentTimeMillis() + ttl; }
    }
    private Map<String, Entry> cache = new HashMap<>();

    public String resolve(String domain) {
        Entry e = cache.get(domain);
        if (e == null || System.currentTimeMillis() > e.expiry) {
            cache.remove(domain);
            return "MISS"; // Logic to query upstream goes here
        }
        return e.ip;
    }
}
//Question-4
public class PlagiarismChecker {
    private Map<String, Set<Integer>> ngramMap = new HashMap<>();

    public void index(int docId, String text, int n) {
        String[] words = text.split(" ");
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder gram = new StringBuilder();
            for (int j = 0; j < n; j++) gram.append(words[i+j]).append(" ");
            ngramMap.computeIfAbsent(gram.toString().trim(), k -> new HashSet<>()).add(docId);
        }
    }
}
//Question-5
public class Analytics {
    private Map<String, LongAdder> pageViews = new ConcurrentHashMap<>();

    public void processEvent(String url) {
        pageViews.computeIfAbsent(url, k -> new LongAdder()).increment();
    }

    public List<Map.Entry<String, Long>> getTopPages(int n) {
        return pageViews.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue().sum(), a.getValue().sum()))
                .limit(n).toList();
    }
}
//Question-6
public class RateLimiter {
    class Bucket {
        double tokens = 1000; long last = System.currentTimeMillis();
        synchronized boolean allow() {
            long now = System.currentTimeMillis();
            tokens = Math.min(1000, tokens + (now - last) * (1000.0/3600000.0));
            last = now;
            if (tokens >= 1) { tokens--; return true; }
            return false;
        }
    }
    private Map<String, Bucket> clients = new ConcurrentHashMap<>();

    public boolean check(String id) {
        return clients.computeIfAbsent(id, k -> new Bucket()).allow();
    }
}
//Question-7
public class Autocomplete {
    class Node { Map<Character, Node> children = new HashMap<>(); boolean isEnd; }
    private Node root = new Node();

    public void insert(String query) {
        Node curr = root;
        for (char c : query.toCharArray())
            curr = curr.children.computeIfAbsent(c, k -> new Node());
        curr.isEnd = true;
    }
    // Search logic uses DFS/BFS from the prefix node
}
//Question-8
public class OpenAddrParking {
    String[] spots = new String[500];

    public int park(String plate) {
        int hash = Math.abs(plate.hashCode() % 500);
        while (spots[hash] != null) { // Linear Probing
            hash = (hash + 1) % 500;
        }
        spots[hash] = plate;
        return hash;
    }
}
//Question-9
public class FraudDetect {
    public void findPairs(int[] txns, int target) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int amt : txns) {
            int complement = target - amt;
            if (map.containsKey(complement)) {
                System.out.println("Fraud Pair Found: " + amt + ", " + complement);
            }
            map.put(amt, amt);
        }
    }
}
//Question-10
import java.util.LinkedHashMap;

public class MultiLevelCache {
    private LinkedHashMap<String, String> l1 = new LinkedHashMap<>(100, 0.75f, true) {
        protected boolean removeEldestEntry(Map.Entry eldest) { return size() > 10000; }
    };
    private Map<String, String> l2 = new ConcurrentHashMap<>(); // SSD Sim

    public String get(String id) {
        if (l1.containsKey(id)) return l1.get(id); // L1 Hit
        if (l2.containsKey(id)) {
            String val = l2.get(id);
            l1.put(id, val); // Promote to L1
            return val;
        }
        return "L3_DB_QUERY";
    }
}


