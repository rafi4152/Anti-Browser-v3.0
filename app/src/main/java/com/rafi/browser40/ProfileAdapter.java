package com.rafi.browser40;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.VH> {

    public interface Listener {
        void onLaunch(JSONObject profile);
        void onStop(JSONObject profile);
        void onMore(JSONObject profile);
        void onToggleSelect(String pid, boolean checked);
        void onLongPress(String pid);
    }

    private final Context ctx;
    private final Listener listener;
    private final List<JSONObject> items = new ArrayList<>();
    private Set<String> selectedIds;
    private boolean selectMode = false;

    public ProfileAdapter(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void submitData(List<JSONObject> list, boolean selectMode, Set<String> selectedIds) {
        this.items.clear();
        this.items.addAll(list);
        this.selectMode = selectMode;
        this.selectedIds = selectedIds;
        notifyDataSetChanged();
    }

    private void bounce(View v) {
        if (!ConfigStore.isBounceAnim(ctx) || v == null) return;
        v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(65).withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
        ).start();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_profile_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final JSONObject p = items.get(position);
        final String pid = p.optString("id", "");
        final String name = p.optString("name", "X-PRO");
        final String user = p.optString("x_user", "");
        final String st = p.optString("x_status", "NEW");
        final String dev = p.optString("device_name", "Real Android");
        final String chr = p.optString("chrome", "138");
        final boolean hasTok = !p.optString("auth_token", "").isEmpty();
        final boolean isRunning = SlotManager.isRunning(pid);
        final boolean isBanned = "SUSPENDED".equals(st) || "DEAD".equals(st);

        if (isBanned) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_banned);
            h.tvName.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvStatus.setText("● BANNED / SUSPENDED" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#FECACA"));
            h.tvMeta.setTextColor(Color.parseColor("#FCA5A5"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_danger);
        } else if (isRunning) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_running);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText("● RUNNING" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#10B981"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_primary);
        } else {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_obsidian);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("LIVE".equals(st) ? "#34D399" : "#00E5FF"));
            h.tvMeta.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_surface);
        }

        h.tvName.setText(name);
        h.tvMeta.setText(dev + " • Chrome " + chr + (hasTok ? " • 🔑 Auth" : ""));

        h.cbSelect.setOnCheckedChangeListener(null);
        if (selectMode) {
            h.cbSelect.setVisibility(View.VISIBLE);
            h.ivStatus.setVisibility(View.GONE);
            h.cbSelect.setChecked(selectedIds != null && selectedIds.contains(pid));
            h.cbSelect.setOnCheckedChangeListener((b, ch) -> listener.onToggleSelect(pid, ch));
        } else {
            h.cbSelect.setVisibility(View.GONE);
            h.ivStatus.setVisibility(View.VISIBLE);
        }

        if (isRunning) {
            h.btnResume.setVisibility(View.VISIBLE);
            h.btnResume.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
            h.btnLaunch.setBackgroundResource(R.drawable.bg_btn_danger);
            h.btnLaunch.setImageResource(R.drawable.ic_stop);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onStop(p); });
        } else {
            h.btnResume.setVisibility(View.GONE);
            h.btnLaunch.setBackgroundResource(isBanned ? R.drawable.bg_btn_danger : R.drawable.bg_btn_primary);
            h.btnLaunch.setImageResource(R.drawable.ic_play);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
        }

        h.btnMore.setOnClickListener(v -> { bounce(v); listener.onMore(p); });
        h.cardRoot.setOnLongClickListener(v -> { listener.onLongPress(pid); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        LinearLayout cardRoot;
        CheckBox cbSelect;
        ImageView ivStatus;
        TextView tvName, tvStatus, tvMeta;
        ImageButton btnResume, btnLaunch, btnMore;

        VH(@NonNull View v) {
            super(v);
            cardRoot = v.findViewById(R.id.cardRoot);
            cbSelect = v.findViewById(R.id.cbSelect);
            ivStatus = v.findViewById(R.id.ivStatusIcon);
            tvName = v.findViewById(R.id.tvProfileName);
            tvStatus = v.findViewById(R.id.tvProfileStatus);
            tvMeta = v.findViewById(R.id.tvProfileMeta);
            btnResume = v.findViewById(R.id.btnResume);
            btnLaunch = v.findViewById(R.id.btnLaunch);
            btnMore = v.findViewById(R.id.btnMore);
        }
    }
}
