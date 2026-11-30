package com.mano.trig;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#190B08"), CARD = Color.parseColor("#2E1810"), OR = Color.parseColor("#FB923C"), TXT = Color.parseColor("#FFF1E8"), SUB = Color.parseColor("#C0A08E"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171");
    static final String[] TR = {"😴 قلة نوم", "☕ قهوة", "😰 توتر", "🍔 أكل دسم", "📱 شاشات", "💧 قلة ماء", "🌡️ جو حار", "🏃 مجهود", "🍬 سكريات", "🚬 تدخين/دخان"};
    static final String[] SY = {"🤕 صداع", "🤢 معدة", "🥱 إرهاق", "🤧 حساسية", "😖 ألم جسم"};
    SharedPreferences sp; JSONArray log; LinearLayout body; SimpleDateFormat f = new SimpleDateFormat("MM/dd", Locale.US);

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("log", log.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { log = new JSONArray(sp.getString("log", "[]")); } catch (Exception e) { log = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    void render() {
        body.removeAllViews(); body.addView(tv("🔍 كاشف المسببات", 28, OR, true));
        body.addView(tv("سجّل أعراضك وعاداتك، والتطبيق يكشف إيه اللي بيرتبط بيها", 14, SUB, false));
        TextView a = tv("＋ سجّلت عرض النهاردة", 16, Color.BLACK, true), c = tv("✅ يوم بدون أعراض (سجّل عاداتي)", 15, TXT, true);
        for (TextView t : new TextView[]{a, c}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(16), dp(14), dp(16), dp(14)); }
        a.setBackground(bg(OR, 16)); c.setBackground(bg(CARD, 16)); a.setOnClickListener(v -> entry(true)); c.setOnClickListener(v -> entry(false)); body.addView(a, lp(14)); body.addView(c, lp(8));

        int n = log.length(), sym = 0; int[] tot = new int[TR.length], hit = new int[TR.length];
        for (int i = 0; i < n; i++) { JSONObject o = log.optJSONObject(i); boolean s = o.optBoolean("s"); if (s) sym++; JSONArray t = o.optJSONArray("t"); for (int j = 0; t != null && j < t.length(); j++) { int k = t.optInt(j); tot[k]++; if (s) hit[k]++; } }
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(14), dp(16), dp(14)); box.setBackground(bg(CARD, 18));
        box.addView(tv("📈 التحليل  (" + n + " تسجيل، " + sym + " فيها أعراض)", 15, OR, true));
        if (n < 6 || sym == 0 || sym == n) box.addView(tv(sym == n && n > 0 ? "كل تسجيلاتك فيها أعراض. سجّل كمان أيام بدون أعراض للمقارنة." : "محتاج ٦ تسجيلات على الأقل، فيها أيام بأعراض وأيام بدونها.", 13, SUB, false), lp(6));
        else {
            double base = (double) sym / n; List<Integer> idx = new ArrayList<>(); for (int k = 0; k < TR.length; k++) if (tot[k] >= 3) idx.add(k);
            Collections.sort(idx, (x, y) -> Double.compare((double) hit[y] / tot[y], (double) hit[x] / tot[x]));
            box.addView(tv("نسبة الأعراض بشكل عام: " + (int) (base * 100) + "٪", 13, SUB, false), lp(4));
            if (idx.isEmpty()) box.addView(tv("لسه مفيش عادة اتسجلت ٣ مرات.", 13, SUB, false), lp(6));
            for (int k : idx) { double r = (double) hit[k] / tot[k]; int col = r > base + 0.2 ? RED : r < base - 0.2 ? GRN : TXT;
                box.addView(tv(TR[k] + ":  " + (int) (r * 100) + "٪ أعراض  (" + hit[k] + "/" + tot[k] + ")" + (r > base + 0.2 ? "  ⚠️ مرتبط" : ""), 14, col, r > base + 0.2), lp(6)); }
            box.addView(tv("ده ارتباط إحصائي بسيط من بياناتك، مش تشخيص. استشر طبيب لو الأعراض مستمرة.", 12, SUB, false), lp(10));
        }
        body.addView(box, lp(14));
        body.addView(tv("🗒️ آخر التسجيلات", 14, SUB, true), lp(16));
        for (int i = n - 1; i >= Math.max(0, n - 15); i--) { final int k = i; JSONObject o = log.optJSONObject(i); JSONArray t = o.optJSONArray("t"); StringBuilder sb = new StringBuilder();
            for (int j = 0; t != null && j < t.length(); j++) sb.append(TR[t.optInt(j)].split(" ")[0]).append(' ');
            TextView r = tv(f.format(new Date(o.optLong("d"))) + "   " + (o.optBoolean("s") ? SY[o.optInt("y")] + "  شدة " + o.optInt("v") : "✅ بدون أعراض") + "\n" + sb, 14, TXT, false);
            r.setPadding(dp(14), dp(10), dp(14), dp(10)); r.setBackground(bg(CARD, 12)); r.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف التسجيل؟").setPositiveButton("حذف", (d, w) -> { log.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(r, lp(6)); }
    }

    void entry(final boolean symptom) {
        final boolean[] sel = new boolean[TR.length]; final int[] sy = {0}, sv = {3};
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(16), dp(12), dp(16), dp(4)); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (symptom) {
            f.addView(tv("العرض:", 14, Color.DKGRAY, true)); final RadioGroup rg = new RadioGroup(this);
            for (int i = 0; i < SY.length; i++) { RadioButton r = new RadioButton(this); r.setText(SY[i]); r.setId(200 + i); rg.addView(r); } rg.check(200); rg.setOnCheckedChangeListener((g, id) -> sy[0] = id - 200); f.addView(rg);
            final TextView st = tv("الشدة: 3 من 5", 14, Color.DKGRAY, true); f.addView(st); SeekBar s = new SeekBar(this); s.setMax(4); s.setProgress(2); f.addView(s);
            s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { public void onProgressChanged(SeekBar x, int p, boolean u) { sv[0] = p + 1; st.setText("الشدة: " + (p + 1) + " من 5"); } public void onStartTrackingTouch(SeekBar x) {} public void onStopTrackingTouch(SeekBar x) {} });
        }
        f.addView(tv("عاداتك آخر ٢٤ ساعة:", 14, Color.DKGRAY, true));
        for (int i = 0; i < TR.length; i++) { final int k = i; CheckBox cb = new CheckBox(this); cb.setText(TR[i]); cb.setOnCheckedChangeListener((x, on) -> sel[k] = on); f.addView(cb); }
        ScrollView s = new ScrollView(this); s.addView(f);
        new AlertDialog.Builder(this).setTitle(symptom ? "تسجيل عرض" : "يوم بدون أعراض").setView(s).setPositiveButton("حفظ", (d, w) -> {
            try { JSONObject o = new JSONObject(); o.put("d", System.currentTimeMillis()); o.put("s", symptom); o.put("y", sy[0]); o.put("v", sv[0]); JSONArray t = new JSONArray(); for (int i = 0; i < sel.length; i++) if (sel[i]) t.put(i); o.put("t", t); log.put(o); } catch (Exception e) {} save(); }).setNegativeButton("إلغاء", null).show();
    }
}
