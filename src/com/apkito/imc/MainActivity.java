package com.apkito.imc;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkito.uikit.Ui;

/**
 * IMC e Peso Ideal — calculadora de IMC (adulto, OMS), faixa de peso saudável,
 * calorias de manutenção (Mifflin-St Jeor) e metas diárias. APKito, com.apkito.imc.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF1D4ED8, C2 = 0xFF38BDF8;
    private static final int DARK = 0xFF0E2450, AMBER = 0xFFFDE68A;

    private Ui ui;
    private EditText peso, altura, idade;
    private TextView[] sexoChips = new TextView[2], ativChips = new TextView[4];
    private int sexo = 0; // 0 masculino, 1 feminino
    private int nivel = 1; // sedentario, leve, moderado, intenso
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKito · La salud en cifras", "IMC y peso ideal",
                "Calculadora de IMC, peso saludable y calorías diarias para hombres y mujeres adultos.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Tus datos", 17, ui.ink, true));

        LinearLayout row = ui.row();
        LinearLayout c1 = ui.col(), c2 = ui.col();
        c1.addView(ui.tv("Peso (kg)", 13, ui.muted, false));
        peso = (EditText) ui.input("P. ej.: 72,5", false);
        c1.addView(peso, ui.match(6));
        c2.addView(ui.tv("Altura (m)", 13, ui.muted, false));
        altura = (EditText) ui.input("Ej.: 1,75", false);
        c2.addView(altura, ui.match(6));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = ui.dp(10);
        row.addView(c1, l1);
        row.addView(c2, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        form.addView(row, ui.match(6));

        form.addView(ui.tv("Edad (años)", 13, ui.muted, false), ui.match(12));
        idade = (EditText) ui.input("Ej.: 30", true);
        idade.setText("30");
        form.addView(idade, ui.match(6));

        form.addView(ui.tv("Sexo (utilizado para las calorías)", 13, ui.muted, false), ui.match(12));
        LinearLayout sr = ui.row();
        String[] so = {"Hombre", "Femenino"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(so[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { sexo = idx; paint(); } });
            sexoChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            sr.addView(c, lp);
        }
        form.addView(sr);

        form.addView(ui.tv("Nivel de actividad", 13, ui.muted, false), ui.match(12));
        String[] at = {"Sedentario", "Ligero", "Moderado", "Intenso"};
        LinearLayout ar1 = ui.row(), ar2 = ui.row();
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView c = ui.chip(at[i], i == 1, C2);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { nivel = idx; paint(); } });
            ativChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            if (i < 2) ar1.addView(c, lp); else ar2.addView(c, lp);
        }
        form.addView(ar1); form.addView(ar2);
        body.addView(form);

        TextView calc = ui.button("Calcular mi IMC", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Tabla de IMC (adultos)", 16, ui.ink, true));
        rules.addView(rule("< 18,5", "Peso bajo"));
        rules.addView(rule("18,5 a 24,9", "Peso adecuado (eutrofia)"));
        rules.addView(rule("25,0 a 29,9", "Sobrepeso / preobesidad"));
        rules.addView(rule("30,0 a 34,9", "Obesidad grado I"));
        rules.addView(rule("35,0 a 39,9", "Obesidad de grado II"));
        rules.addView(rule("≥ 40,0", "Obesidad de grado III"));
        rules.addView(ui.tv("El IMC no distingue entre músculo y grasa y no es válido para niños, mujeres embarazadas ni deportistas. Para una evaluación individual, consulta a un nutricionista o a un médico.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        TextView foot = ui.tv("Elaborado por APKito · Estimación informativa, no es un diagnóstico médico.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paint();
    }

    private LinearLayout rule(String r, String d) {
        LinearLayout l = ui.row();
        l.setPadding(0, ui.dp(5), 0, ui.dp(5));
        TextView a = ui.tv(r, 13.5f, C1, true);
        a.setWidth(ui.dp(110));
        l.addView(a);
        l.addView(ui.tv(d, 13.5f, ui.ink, false), ui.weight(1f));
        return l;
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == sexo;
            sexoChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            sexoChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            sexoChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
        for (int i = 0; i < 4; i++) {
            boolean on = i == nivel;
            ativChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            ativChips[i].setBackground(on ? ui.rd(C2, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            ativChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB7CBEF, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double p = Ui.parse(peso.getText().toString());
        double h = Ui.parse(altura.getText().toString());
        double id = Ui.parse(idade.getText().toString());
        if (!(p > 0) || p > 400) { ui.toast("Indica el peso en kg (p. ej.: 72,5)"); return; }
        if (!(h > 0)) { ui.toast("Indica la altura en metros (p. ej.: 1,75)"); return; }
        if (h > 3) h = h / 100.0; // aceitou cm
        if (h < 0.8 || h > 2.5) { ui.toast("Altura fuera del rango (0,8 a 2,5 m)"); return; }
        if (!(id >= 14) || id > 110) id = 30;
        double imc = p / (h * h);

        String cls, tip;
        int col;
        if (imc < 18.5) { cls = "Peso bajo"; col = 0xFFF59E0B; tip = "Consulta a un nutricionista para evaluar el aumento de peso saludable."; }
        else if (imc < 25) { cls = "Peso adecuado"; col = 0xFF22C55E; tip = "¡Enhorabuena! Mantén una alimentación equilibrada y una actividad física regular."; }
        else if (imc < 30) { cls = "Sobrepeso"; col = 0xFFF97316; tip = "Pequeños ajustes (porciones, caminatas) ya reducen el riesgo."; }
        else if (imc < 35) { cls = "Obesidad grado I"; col = 0xFFEF4444; tip = "Busque seguimiento médico o nutricional."; }
        else if (imc < 40) { cls = "Obesidad de grado II"; col = 0xFFDC2626; tip = "El seguimiento profesional es importante para tu salud."; }
        else { cls = "Obesidad de grado III"; col = 0xFFB91C1C; tip = "Busca asesoramiento médico especializado."; }

        double idealMin = 18.5 * h * h, idealMax = 24.9 * h * h;

        double tmb = 10 * p + 6.25 * (h * 100) - 5 * id + (sexo == 0 ? 5 : -161);
        double[] fatores = {1.2, 1.375, 1.55, 1.725};
        double gasto = tmb * fatores[nivel];

        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv("SU IMC", 11.5f, 0xFFB7CBEF, true));
        LinearLayout bigRow = ui.row();
        bigRow.setGravity(Gravity.BOTTOM);
        bigRow.addView(ui.tv(Ui.num(imc, 1), 40, AMBER, true));
        TextView clsV = ui.tv(cls, 15, col, true);
        clsV.setPadding(ui.dp(12), 0, 0, ui.dp(6));
        bigRow.addView(clsV);
        panel.addView(bigRow, ui.match(2));
        panel.addView(ui.tv(tip, 12.5f, 0xFFB7CBEF, false));
        panel.addView(ui.divider());
        kv(panel, "Peso saludable (IMC 18,5-24,9)", Ui.num(idealMin, 1) + " a " + Ui.num(idealMax, 1) + "kg", 0xFFFFFFFF, true);
        double dif = 0;
        if (p < idealMin) dif = idealMin - p; else if (p > idealMax) dif = p - idealMax;
        if (dif > 0) kv(panel, p < idealMin ? "Faltan para el rango" : "Por encima del rango", Ui.num(dif, 1) + "kg", 0xFFFDE68A, true);
        else kv(panel, "Estás dentro del rango", "✓", 0xFF22C55E, true);
        kv(panel, "TMB (metabolismo basal)", Ui.num(tmb, 0) + "kcal/día", 0xFFFFFFFF, false);
        kv(panel, "Gasto diario estimado", Ui.num(gasto, 0) + "kcal/día", 0xFFFFFFFF, true);
        out.addView(panel);

        // gauge card
        LinearLayout gc = ui.card();
        gc.addView(ui.tv("Dónde te encuentras en la escala", 15.5f, ui.ink, true));
        GaugeView gv = new GaugeView(this, (float) imc);
        gc.addView(gv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(86)) {{ topMargin = ui.dp(8); }});
        out.addView(gc);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("Objetivos de calorías", 15.5f, ui.ink, true));
        tc.addView(ui.kv("Perder peso (~0,5 kg/semana) −500 kcal", Ui.num(gasto - 500, 0) + "kcal", ui.ink, true));
        tc.addView(ui.kv("Mantener el peso", Ui.num(gasto, 0) + "kcal", ui.ink, true));
        tc.addView(ui.kv("Ganar masa (+300 kcal)", Ui.num(gasto + 300, 0) + "kcal", ui.ink, true));
        tc.addView(ui.tv("Fórmula de Mifflin-St Jeor para adultos. Nunca ingieras menos de 1200 kcal/día (mujeres) o 1500 kcal/día (hombres) sin supervisión médica.", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }

    /** Horizontal IMC gauge bar with a marker. */
    static class GaugeView extends View {
        private final float imc;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint m = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);

        GaugeView(Activity a, float imc) {
            super(a);
            this.imc = imc;
            m.setColor(0xFF211A2E);
            t.setColor(0xFF7C7287);
            t.setTextSize(10.5f * a.getResources().getDisplayMetrics().scaledDensity);
            t.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), pad = 8;
            float top = 14, barH = 18;
            float x0 = pad, x1 = w - pad;
            // segments mapped 15..40 kg/m2
            float lo = 15, hi = 40;
            float[][] seg = {{15, 18.5f, 0xFF60A5FA}, {18.5f, 25, 0xFF22C55E}, {25, 30, 0xFFF97316}, {30, 35, 0xFFEF4444}, {35, 40, 0xFF991B1B}};
            for (float[] s : seg) {
                float a = x0 + (s[0] - lo) / (hi - lo) * (x1 - x0);
                float b = x0 + (s[1] - lo) / (hi - lo) * (x1 - x0);
                p.setColor((int) s[2]);
                c.drawRoundRect(new RectF(a + 1, top, b - 1, top + barH), 8, 8, p);
            }
            float v = Math.max(lo, Math.min(hi, imc));
            float x = x0 + (v - lo) / (hi - lo) * (x1 - x0);
            // marker
            m.setColor(0xFF211A2E);
            c.drawCircle(x, top + barH / 2f, 9, m);
            p.setColor(Color.WHITE);
            c.drawCircle(x, top + barH / 2f, 4, p);
            // labels
            c.drawText("15", x0 + 6, top + barH + 16, t);
            c.drawText("18,5", x0 + (18.5f - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("25", x0 + (25 - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("30", x0 + (30 - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("40+", x1 - 10, top + barH + 16, t);
        }
    }
}
