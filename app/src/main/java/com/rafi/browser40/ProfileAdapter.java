package com.rafi.browser40;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
        void onVault(JSONObject profile);
        void onMore(JSONObject profile);
        void onToggleSelect(String pid, boolean checked);
        void onLongPress(String pid);
    }

    private static final int[] JEWEL_BGS = {
        R.drawable.bg_card_cyan, R.drawable.bg_card_emerald, R.drawable.bg_card_purple,
        R.drawable.bg_card_blue, R.drawable.bg_card_gold, R.drawable.bg_card_pink
    };

    private final Context ctx;
    private final Listener listener;
    private final List<JSONObject> items = new ArrayList<>();
    private Set<String> selectedIds;
    private boolean selectMode = false;
    private String highlightPid = "";
    private String highlightAction = "MINIMIZED";

    public ProfileAdapter(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setHighlightPid(String pid, String action) {
        this.highlightPid = pid == null ? "" : pid;
        this.highlightAction = action == null ? "MINIMIZED" : action;
    }

    public int indexOfPid(String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        for (int i = 0; i < items.size(); i++) {
            if (pid.equals(items.get(i).optString("id"))) return i;
        }
        return -1;
    }

    public void submitData(List<JSONObject> list, boolean selectMode, Set<String> selectedIds) {
        this.items.clear();
        this.items.addAll(list);
        this.selectMode = selectMode;
        this.selectedIds = selectedIds;
        notifyDataSetChanged();
    }

    private void bounce(View v) {
        HapticEngine.play(ctx, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(ctx) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void pulseReturnedCard(final View v) {
        if (v == null) return;
        v.animate().scaleX(1.05f).scaleY(1.05f).translationY(-10f).translationX(12f).setDuration(140).withLayer().withEndAction(() ->
            v.animate().scaleX(0.98f).scaleY(0.98f).translationY(0f).translationX(-12f).setDuration(120).withLayer().withEndAction(() ->
                v.animate().scaleX(1.04f).scaleY(1.04f).translationY(-6f).translationX(8f).setDuration(120).withLayer().withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).translationY(0f).translationX(0f).setDuration(130).withLayer().start()
                ).start()
            ).start()
        ).start();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_profile_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final JSONObject p = items.get(position);
        final String pid = p.optString("id", "");
        final String rawName = p.optString("name", "X-PRO");
        final String user = p.optString("x_user", "");
        final String st = p.optString("x_status", "NEW");
        final String dev = p.optString("device_name", "Real Android");
        final String chr = p.optString("chrome", "138");
        final String tok = p.optString("auth_token", "");
        final String created = p.optString("created_at", "--");
        final String lastOp = p.optString("last_opened", "");
        final boolean isRunning = SlotManager.isRunning(ctx, pid);
        final boolean isBanned = "SUSPENDED".equals(st) || "DEAD".equals(st);
        final boolean isHighlighted = !highlightPid.isEmpty() && highlightPid.equals(pid);

        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(ctx);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(ctx));
        float density = ctx.getResources().getDisplayMetrics().density;

        if (isHighlighted) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_highlight);
            h.tvName.setTextColor(Color.parseColor("#00E5FF"));
            String tag = "STOPPED".equals(highlightAction) ? "⏹ STOPPED HERE" : "📍 RETURNED HERE";
            h.tvStatus.setText(tag + " • " + ("LIVE".equals(st) ? "LIVE" : st) + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.WHITE);
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#CBD5E1"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
            pulseReturnedCard(h.cardRoot);
            highlightPid = "";
        } else if (isBanned) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_banned);
            h.tvName.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvStatus.setText("✕ BANNED" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#FECACA"));
            h.tvMeta.setTextColor(Color.parseColor("#FCA5A5"));
            h.tvToken.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvTimestamps.setTextColor(Color.parseColor("#FCA5A5"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_danger);
        } else if (isRunning) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_running);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText("● RUNNING" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_primary);
        } else if (th.isLight) {
            h.cardRoot.setBackground(ThemeMorphEngine.make3DCardOriented(th.cardTop, th.cardBot, th.accent1, th.radiusDp, density, th.orientation));
            h.tvName.setTextColor(th.txtPrimary);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#059669") : th.accent1);
            h.tvMeta.setTextColor(th.txtSecondary);
            h.tvToken.setTextColor(Color.parseColor("#B45309"));
            h.tvTimestamps.setTextColor(th.txtSecondary);
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
        } else {
            int shift = (th.presetNumber + position) % (JEWEL_BGS.length + 1);
            if (shift == JEWEL_BGS.length) {
                h.cardRoot.setBackground(ThemeMorphEngine.make3DCardOriented(th.cardTop, th.cardBot, th.accent1, th.radiusDp, density, th.orientation));
            } else {
                h.cardRoot.setBackgroundResource(JEWEL_BGS[shift]);
            }
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#34D399") : Color.parseColor("#00E5FF"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#F59E0B"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_surface);
        }

        h.tvName.setTypeface(tf, Typeface.BOLD);
        h.tvStatus.setTypeface(tf, Typeface.NORMAL);
        h.btnCardVault.setTypeface(tf, Typeface.BOLD);

        String displayTitle = (!user.isEmpty() && rawName.equalsIgnoreCase("@" + user)) ? ("X-PRO " + p.optInt("serial", position + 1)) : rawName;
        h.tvName.setText((p.optBoolean("pinned", false) ? "📌 " : "") + "#" + p.optInt("serial", position + 1) + " • " + displayTitle);
        h.tvMeta.setText(dev + " • Chrome " + chr + " • " + p.optString("folder", "X Main"));
        String shortTok = tok.isEmpty() ? "🔑 No Token" : ("🔑 " + (tok.length() > 14 ? tok.substring(0, 14) + "..." : tok));
        h.tvToken.setText(shortTok);
        h.tvTimestamps.setText("🕒 তৈরি: " + created + (lastOp.isEmpty() ? "" : (" • রান: " + lastOp)));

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

        h.btnCardVault.setOnClickListener(v -> { bounce(v); listener.onVault(p); });
        h.btnMore.setOnClickListener(v -> { bounce(v); listener.onMore(p); });
        h.cardRoot.setOnLongClickListener(v -> { HapticEngine.play(ctx, v, HapticEngine.PATTERN_EDIT_SAVE); listener.onLongPress(pid); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        LinearLayout cardRoot;
        CheckBox cbSelect;
        ImageView ivStatus;
        TextView tvName, tvStatus, tvMeta, tvToken, tvTimestamps;
        ImageButton btnResume, btnLaunch, btnMore;
        Button btnCardVault;

        VH(@NonNull View v) {
            super(v);
            cardRoot = v.findViewById(R.id.cardRoot);
            cbSelect = v.findViewById(R.id.cbSelect);
            ivStatus = v.findViewById(R.id.ivStatusIcon);
            tvName = v.findViewById(R.id.tvProfileName);
            tvStatus = v.findViewById(R.id.tvProfileStatus);
            tvMeta = v.findViewById(R.id.tvProfileMeta);
            tvToken = v.findViewById(R.id.tvTokenPreview);
            tvTimestamps = v.findViewById(R.id.tvTimestamps);
            btnResume = v.findViewById(R.id.btnResume);
            btnLaunch = v.findViewById(R.id.btnLaunch);
            btnMore = v.findViewById(R.id.btnMore);
            btnCardVault = v.findViewById(R.id.btnCardVault);
        }
    }
}
