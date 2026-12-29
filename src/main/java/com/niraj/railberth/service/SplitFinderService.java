package com.niraj.railberth.service;

import com.niraj.railberth.model.Segment;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SplitFinderService {

    private static final int MAX_RESULTS = 3;
    private static final int MAX_SEGMENTS = 4;

    private final RailApiService railApi;

    public SplitFinderService(RailApiService railApi) {
        this.railApi = railApi;
    }

    public List<List<Segment>> findSplits(String train, String date, String cls) {
        List<String> stations = railApi.getMajorStations(train);
        int n = stations.size();
        if (n < 2) {
            return List.of();
        }

        // इस रिक्वेस्ट में जोड़ी दोबारा न जाँचने के लिए।
        Map<Long, Boolean> seen = new HashMap<>();

        Deque<State> queue = new ArrayDeque<>();
        queue.add(new State(0, new ArrayList<>()));
        List<List<Segment>> results = new ArrayList<>();

        while (!queue.isEmpty() && results.size() < MAX_RESULTS) {
            State cur = queue.poll();
            if (cur.index() == n - 1) {
                results.add(cur.path());
                continue;
            }
            if (cur.path().size() >= MAX_SEGMENTS) {
                continue;
            }
            // दूर वाला स्टेशन पहले देखो, ताकि कम टुकड़ों वाले रास्ते आगे रहें।
            for (int j = n - 1; j > cur.index(); j--) {
                final int to = j;
                long key = (long) cur.index() * n + j;
                boolean ok = seen.computeIfAbsent(key,
                        k -> railApi.isAvailable(train, stations.get(cur.index()), stations.get(to), date, cls));
                if (ok) {
                    List<Segment> next = new ArrayList<>(cur.path());
                    next.add(new Segment(stations.get(cur.index()), stations.get(j), "AVAILABLE"));
                    queue.add(new State(j, next));
                }
            }
        }
        return results;
    }

    private record State(int index, List<Segment> path) {}
}