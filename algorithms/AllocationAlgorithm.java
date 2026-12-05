package algorithms;

import java.time.LocalDateTime;
import java.util.*;
import model.ReplenishmentRequest;

public class AllocationAlgorithm {

    /** Priority-weighted proportional allocation with redistribution of leftovers. */
    public static Map<ReplenishmentRequest, Integer> allocate(
            int available, List<ReplenishmentRequest> reqs, LocalDateTime now) {

        Map<ReplenishmentRequest, Integer> result = new LinkedHashMap<>();
        Map<ReplenishmentRequest, Integer> need = new LinkedHashMap<>();
        for (ReplenishmentRequest r : reqs) {
            result.put(r, 0);
            need.put(r, r.remaining());
        }

        int remaining = available;
        while (remaining > 0) {
            List<ReplenishmentRequest> active = new ArrayList<>();
            double sumW = 0;
            for (ReplenishmentRequest r : reqs) {
                if (need.get(r) > 0) {
                    active.add(r);
                    sumW += r.priorityScore(now) * need.get(r);
                }
            }
            if (active.isEmpty()) break;

            int given = 0;
            int pool = remaining;
            for (ReplenishmentRequest r : active) {
                double w = r.priorityScore(now) * need.get(r);
                int share = Math.min((int) Math.floor(pool * w / sumW), need.get(r));
                result.merge(r, share, Integer::sum);
                need.merge(r, -share, Integer::sum);
                given += share;
            }
            remaining -= given;

            if (given == 0) {   // rounding left only a few units: highest score first
                active.sort((a, b) -> Double.compare(b.priorityScore(now), a.priorityScore(now)));
                for (ReplenishmentRequest r : active) {
                    if (remaining == 0) break;
                    result.merge(r, 1, Integer::sum);
                    need.merge(r, -1, Integer::sum);
                    remaining--;
                }
            }
        }
        return result;
    }
}