package com.rafi.antibrsr30;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class SmartBatchEngine {

    public interface BatchMutator {
        boolean apply(JSONObject profile, int matchIndex) throws Exception;
    }

    public static class BatchResult {
        public int totalMatched;
        public int totalUpdated;
        public int chunksRun;
        public String logSummary;
    }

    public static BatchResult runChunkedUpdate(Context ctx, Set<String> selectedIds, String opName, BatchMutator mutator) {
        BatchResult res = new BatchResult();
        if (selectedIds == null || selectedIds.isEmpty()) {
            res.logSummary = "⚠️ কোনো প্রোফাইল সিলেক্ট করা হয়নি!";
            return res;
        }
        ProfileStore.saveUndoSnapshot(ctx);
        JSONArray all = ProfileStore.loadProfiles(ctx);
        int chunkSize = Math.max(10, DevConfigStore.getBatchChunkSize(ctx));
        List<Integer> matchedIndices = new ArrayList<>();
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            if (o != null && selectedIds.contains(o.optString("id"))) matchedIndices.add(i);
        }
        res.totalMatched = matchedIndices.size();
        StringBuilder log = new StringBuilder("⚡ SMART BATCH REPORT: ").append(opName).append("\n");
        log.append("• Selected: ").append(res.totalMatched).append(" | Chunk Size: ").append(chunkSize).append("\n");

        int matchCounter = 0;
        for (int start = 0; start < matchedIndices.size(); start += chunkSize) {
            int end = Math.min(matchedIndices.size(), start + chunkSize);
            int chunkOk = 0;
            res.chunksRun++;
            for (int j = start; j < end; j++) {
                int idx = matchedIndices.get(j);
                try {
                    JSONObject p = all.getJSONObject(idx);
                    if (mutator.apply(p, matchCounter++)) {
                        all.put(idx, p);
                        chunkOk++;
                        res.totalUpdated++;
                    }
                } catch (Exception ignored) {}
            }
            log.append("  └ Batch #").append(res.chunksRun).append(" (").append(start + 1).append("–").append(end).append("): ").append(chunkOk).append(" updated ✅\n");
        }
        ProfileStore.saveProfiles(ctx, all);
        log.append("✅ Total Updated: ").append(res.totalUpdated).append(" (Undo Snapshot Saved 🛡️)");
        res.logSummary = log.toString();
        ProfileStore.logBug(ctx, "BATCH_OP", opName + " -> " + res.totalUpdated + "/" + res.totalMatched);
        return res;
    }

    public static BatchResult bulkAssignOfflineIdentities(Context ctx, Set<String> selectedIds) {
        return runChunkedUpdate(ctx, selectedIds, "Bulk Offline Identity Gen", (p, i) -> {
            JSONObject id = LocalAiEngine.generateOfflineIdentity(ctx);
            if (p.optString("x_pass").trim().isEmpty()) p.put("x_pass", id.optString("pass"));
            if (p.optString("dob").trim().isEmpty()) p.put("dob", id.optString("dob"));
            if (p.optString("note").trim().isEmpty()) p.put("note", "Name: " + id.optString("name"));
            return true;
        });
    }

    public static BatchResult bulkRotateDeviceFingerprints(Context ctx, Set<String> selectedIds) {
        final Random r = new Random();
        return runChunkedUpdate(ctx, selectedIds, "Bulk Device Fingerprint Rotate", (p, i) -> {
            int preset = r.nextInt(40);
            JSONObject dev = FingerprintDatabase.pickDeviceForProfile(ctx, p.optString("id"), preset);
            p.put("fp_preset", preset);
            p.put("ua", dev.optString("ua", FingerprintDatabase.pickRandomMobileUA(ctx)));
            return true;
        });
    }

    public static BatchResult bulkRotateRoundRobinProxies(Context ctx, Set<String> selectedIds, List<String> proxyPool) {
        if (proxyPool == null || proxyPool.isEmpty()) {
            BatchResult empty = new BatchResult();
            empty.logSummary = "⚠️ প্রক্সি লিস্ট খালি!";
            return empty;
        }
        return runChunkedUpdate(ctx, selectedIds, "Round-Robin Proxy Assign", (p, i) -> {
            p.put("proxy", proxyPool.get(i % proxyPool.size()).trim());
            return true;
        });
    }
}
