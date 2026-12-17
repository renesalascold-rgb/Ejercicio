package mx.calistenia.widgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Dibuja los widgets con el estilo Agresivo de la app: cuadros cortados en diagonal,
 * letreros que llenan el ancho y líneas de velocidad. Color de la app = pendiente, oro = hecho.
 */
final class Arte {

    static final int TINTA = 0xFF0A0A0F;
    static final int ORO = 0xFFFFC21A;
    static final int BLANCO = 0xFFFFFFFF;
    private static final float ALTO_MAY = 0.675f; // altura de las mayúsculas del letrero
    private static final float INCLINA = (float) Math.tan(Math.toRadians(9));
    private static final Set<String> CORTAS = new HashSet<>(Arrays.asList("A", "AL", "CON", "DE", "DEL", "EL", "EN", "LA", "LAS", "LOS", "PARA", "POR", "SIN", "SU", "TU", "UN", "UNA", "Y", "O"));
    private static Typeface[] letras;
    private static Typeface texto;

    private final Canvas c;
    private final float d;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    private Arte(Canvas c, float d) {
        this.c = c;
        this.d = d;
    }

    private static synchronized void fuentes(Context x) {
        if (letras != null) return;
        Typeface[] l = new Typeface[4];
        int[] anchos = { 60, 85, 115, 150 };
        for (int i = 0; i < 4; i++) l[i] = Typeface.createFromAsset(x.getAssets(), "widgets/letra" + anchos[i] + ".ttf");
        texto = Typeface.createFromAsset(x.getAssets(), "widgets/texto.ttf");
        letras = l;
    }

    /* ---------- piezas ---------- */

    /** Cuadro cortado: el borde de arriba y el de abajo suben hacia la derecha. */
    private static Path cuadro(float x0, float yi, float x1, float yd, float x2, float ya, float x3, float yb) {
        Path q = new Path();
        q.moveTo(x0, yi);
        q.lineTo(x1, yd);
        q.lineTo(x2, ya);
        q.lineTo(x3, yb);
        q.close();
        return q;
    }

    private void llena(Path q, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(q, p);
    }

    /** Líneas de velocidad que salen de un punto y dejan libre el centro. */
    private void rayos(Path recorte, float cx, float cy, float libre, float lejos, int color) {
        c.save();
        c.clipPath(recorte);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        for (int i = 0; i < 52; i++) {
            double a = Math.toRadians(i * 360.0 / 52 + (i * 37 % 11) * 0.45), g = Math.toRadians(0.5 + (i * 53 % 7) * 0.16);
            float r0 = libre * (1f + (i * 29 % 9) * 0.11f);
            Path t = new Path();
            t.moveTo(cx + r0 * (float) Math.cos(a), cy + r0 * (float) Math.sin(a));
            t.lineTo(cx + lejos * (float) Math.cos(a - g), cy + lejos * (float) Math.sin(a - g));
            t.lineTo(cx + lejos * (float) Math.cos(a + g), cy + lejos * (float) Math.sin(a + g));
            t.close();
            c.drawPath(t, p);
        }
        c.restore();
    }

    private void fuente(Typeface t, float tam) {
        p.setTypeface(t);
        p.setTextSize(tam);
        p.setTextScaleX(1f);
        p.setStyle(Paint.Style.FILL);
    }

    /**
     * Letrero que llena el ancho: elige el ancho de letra que mejor cabe con esa altura de mayúscula.
     * Devuelve la altura que de verdad usó. (x, y) es la esquina de arriba a la izquierda.
     */
    private float letrero(String t, float x, float y, float ancho, float alto, int color, boolean borde) {
        float tam = alto / ALTO_MAY, w = 0;
        int i = letras.length - 1;
        for (; i >= 0; i--) {
            fuente(letras[i], tam);
            w = p.measureText(t);
            if (w <= ancho) break;
        }
        if (i < 0) {
            tam *= ancho / Math.max(1f, w);
            fuente(letras[0], tam);
            w = p.measureText(t);
        }
        p.setTextScaleX(Math.max(0.9f, Math.min(1.14f, ancho / Math.max(1f, w))));
        float usa = tam * ALTO_MAY, base = y + usa;
        if (borde) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(tam * 0.11f);
            p.setColor(TINTA);
            c.drawText(t, x, base, p);
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawText(t, x, base, p);
        p.setTextScaleX(1f);
        return usa;
    }

    /** La mayúscula más alta con la que el texto todavía cabe en ese ancho. */
    private float altoQueCabe(String t, float ancho) {
        fuente(letras[0], 100);
        return ancho / Math.max(1f, p.measureText(t)) * 100 * ALTO_MAY;
    }

    /** Rótulo de cómic: cajita con el borde derecho inclinado. Devuelve su alto. */
    private float rotulo(String t, float x, float y, float tam, int fondo, int tinta) {
        fuente(texto, tam);
        float w = p.measureText(t) + tam * 1.35f, h = tam * 1.62f, s = h * INCLINA * 1.6f;
        llena(cuadro(x, y, x + w, y, x + w - s, y + h, x, y + h), fondo);
        p.setColor(tinta);
        c.drawText(t, x + tam * 0.55f, y + h * 0.5f + tam * 0.345f, p);
        return h;
    }

    private void renglon(String t, float x, float base, float tam, float ancho, int color) {
        fuente(texto, tam);
        float w = p.measureText(t);
        if (w > ancho) p.setTextSize(tam * ancho / w);
        p.setColor(color);
        c.drawText(t, x, base, p);
    }

    private void boton(String t, float x, float y, float w, float h, int fondo, int tinta) {
        float s = h * INCLINA;
        llena(cuadro(x + s, y, x + w, y, x + w - s, y + h, x, y + h), fondo);
        float alto = Math.min(h * 0.40f, 20 * d), tam = alto / ALTO_MAY, a = 0;
        int i = letras.length - 1;
        for (; i > 0; i--) {
            fuente(letras[i], tam);
            a = p.measureText(t);
            if (a <= w - 2 * s - 18 * d) break;
        }
        if (i == 0) {
            fuente(letras[0], tam);
            a = p.measureText(t);
            float cabe = w - 2 * s - 10 * d;
            if (a > cabe) {
                p.setTextSize(tam * cabe / a);
                a = cabe;
            }
        }
        p.setColor(tinta);
        c.drawText(t, x + (w - a) / 2, y + h / 2 + alto / 2, p);
    }

    /** Los 7 días de la semana como barras inclinadas. */
    private void semana(Datos x, float x0, float y, float w, float h, int lleno, int vacio, int marca, int letra) {
        String[] l = { "L", "M", "M", "J", "V", "S", "D" };
        float g = Math.max(2 * d, w * 0.018f), a = (w - 6 * g) / 7, s = h * INCLINA;
        for (int i = 0; i < 7; i++) {
            float px = x0 + i * (a + g);
            Path q = cuadro(px + s / 2, y, px + a + s / 2, y, px + a - s / 2, y + h, px - s / 2, y + h);
            llena(q, x.semana[i] ? lleno : vacio);
            if (i == x.hoyEs && !x.semana[i]) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeJoin(Paint.Join.MITER);
                p.setStrokeWidth(2 * d);
                p.setColor(marca);
                c.drawPath(q, p);
            }
            if (h >= 15 * d) {
                fuente(texto, Math.min(h * 0.52f, a * 0.62f));
                p.setColor(x.semana[i] ? letra : marca);
                c.drawText(l[i], px + (a - p.measureText(l[i])) / 2, y + h / 2 + p.getTextSize() * 0.345f, p);
            }
        }
    }

    private static String une(String[] w, int de, int a) {
        StringBuilder b = new StringBuilder();
        for (int i = de; i < a; i++) {
            if (i > de) b.append(' ');
            b.append(w[i]);
        }
        return b.toString();
    }

    /** Parte el nombre de la rutina en uno o dos renglones parejos. */
    static List<String> renglones(String nombre, int max) {
        List<String> o = new ArrayList<>();
        for (String parte : Datos.limpiar(nombre).split("\\s*[·:]\\s*|\\s+[–-]\\s+")) {
            if (parte.isEmpty()) continue;
            String[] w = parte.split(" ");
            if (w.length < 2 || parte.length() <= 10) {
                o.add(parte);
                continue;
            }
            int corte = 0;
            float mejor = 1e9f;
            for (int i = 1; i < w.length; i++) {
                if (CORTAS.contains(w[i - 1])) continue;
                int a = une(w, 0, i).length(), b = une(w, i, w.length).length();
                float v = Math.max(a, b) + (a > b ? 0.5f : 0f);
                if (v < mejor) {
                    mejor = v;
                    corte = i;
                }
            }
            if (corte == 0) o.add(parte);
            else {
                o.add(une(w, 0, corte));
                o.add(une(w, corte, w.length));
            }
        }
        while (o.size() > max) {
            int k = 0, m = Integer.MAX_VALUE;
            for (int i = 0; i + 1 < o.size(); i++) {
                int l = o.get(i).length() + o.get(i + 1).length();
                if (l < m) {
                    m = l;
                    k = i;
                }
            }
            o.set(k, o.get(k) + " " + o.remove(k + 1));
        }
        return o;
    }

    private static String num(int n) {
        return NumberFormat.getIntegerInstance(new Locale("es", "MX")).format(n);
    }

    /* ---------- widgets ---------- */

    static Bitmap racha(Context x, Datos a, int wpx, int hpx, float d) {
        fuentes(x);
        Bitmap b = Bitmap.createBitmap(wpx, hpx, Bitmap.Config.ARGB_8888);
        Arte k = new Arte(new Canvas(b), d);
        float w = wpx, h = hpx, m = 5 * d, corte = Math.min(w * 0.07f, 16 * d), in = 13 * d;
        boolean ok = a.cumplio;
        int fondo = ok ? ORO : TINTA, tinta = ok ? TINTA : BLANCO;
        Path q = cuadro(m, m + corte, w - m, m, w - m, h - m - corte, m, h - m);
        k.llena(q, fondo);
        if (!ok) k.rayos(q, w * 0.5f, h * 0.46f, w * 0.42f, w + h, 0x14FFFFFF);
        float x0 = m + in, x1 = w - m - in, y = m + corte + 7 * d;
        float tam = Math.max(10 * d, Math.min(13 * d, w * 0.083f));
        y += k.rotulo(a.racha == 1 ? "Día de racha" : "Días de racha", x0, y, tam, ok ? TINTA : ORO, ok ? BLANCO : TINTA) + 9 * d;

        boolean chico = h < 140 * d;
        float pie = h - m - corte * 0.5f - (chico ? 6 : 11) * d, tp = chico ? 0 : Math.max(10 * d, Math.min(13 * d, w * 0.08f));
        String t = ok ? (a.hechos >= a.meta ? "Meta cumplida" : "Hoy ya cuenta") : a.racha > 0 ? "Se rompe en " + a.horas + " h" : "Hoy puede ser el día 1";
        if (!chico) k.renglon(t, x0, pie, tp, x1 - x0 - corte, tinta);
        float hs = chico ? 10 * d : Math.max(13 * d, Math.min(22 * d, h * 0.12f)), ys = pie - tp - 6 * d - hs;
        k.semana(a, x0 + 1 * d, ys, x1 - x0 - 2 * d, hs, ok ? TINTA : ORO, ok ? 0x330A0A0F : 0xFF343744, tinta, ok ? ORO : TINTA);

        float alto = ys - 9 * d - y;
        String n = String.valueOf(a.racha);
        float uso = Math.max(10 * d, Math.min(alto, (x1 - x0) * 0.62f));
        k.letrero(n, x0 - 1 * d, y + (alto - uso) / 2, n.length() == 1 ? Math.min(x1 - x0, uso * 1.45f) : x1 - x0, uso, tinta, false);
        return b;
    }

    static Bitmap hoy(Context x, Datos a, int wpx, int hpx, float d) {
        fuentes(x);
        Bitmap b = Bitmap.createBitmap(wpx, hpx, Bitmap.Config.ARGB_8888);
        Arte k = new Arte(new Canvas(b), d);
        float w = wpx, h = hpx, m = 5 * d, corte = Math.min(w * 0.05f, 16 * d), in = 13 * d, parte = w * 0.64f, sesgo = 12 * d, hueco = 5 * d;
        boolean ok = a.cumplio, hay = !a.rutina.isEmpty(), bajo = h < 135 * d; // bajo: solo lo indispensable
        // a la altura de la división, el corte lleva la misma pendiente que en todo el ancho
        float medio = corte * (1 - (parte - m) / (w - 2 * m));
        Path izq = cuadro(m, m + corte, parte, m + medio, parte - sesgo, h - m - corte + medio, m, h - m);
        Path der = cuadro(parte + hueco, m + medio, w - m, m, w - m, h - m - corte, parte + hueco - sesgo, h - m - corte + medio);
        int fondo = ok ? ORO : a.acento, tinta = ok ? TINTA : BLANCO;
        k.llena(izq, fondo);
        k.rayos(izq, parte * 0.66f, h * 0.40f, h * 0.42f, w, 0x38000000);

        float x0 = m + in, x1 = parte - sesgo - 8 * d, y = m + corte + 5 * d;
        float tam = Math.max(10 * d, Math.min(13 * d, h * 0.082f));
        if (!bajo) y += k.rotulo(ok ? "Hoy ya cumpliste" : hay ? "Hoy toca" : "Para empezar", x0, y, tam, ok ? TINTA : BLANCO, ok ? BLANCO : TINTA) + 8 * d;

        float hb = Math.max(34 * d, Math.min(52 * d, h * 0.27f)), yb = h - m - corte * 0.45f - 8 * d - hb;
        k.boton(ok ? "OTRA VEZ" : hay ? "ENTRENAR" : "ELEGIR RUTINA", x0, yb, x1 - x0, hb, TINTA, BLANCO);

        float tp = Math.max(10 * d, Math.min(13 * d, h * 0.08f));
        String sub = ok
            ? a.hechaSeries + (a.hechaSeries == 1 ? " serie" : " series") + (a.hechaKg > 0 ? ", " + num(a.hechaKg) + " kg" : "") + ", " + a.hechaMin + " min"
            : hay ? a.ejercicios + (a.ejercicios == 1 ? " ejercicio, " : " ejercicios, ") + a.minutos + " min" : "";
        float ysub = yb - 8 * d;
        boolean cabeSub = !sub.isEmpty() && ysub - tp - y > 34 * d;
        if (cabeSub) k.renglon(sub, x0, ysub, tp, x1 - x0, tinta);
        float libre = (cabeSub ? ysub - tp - 5 * d : yb - 9 * d) - y;
        String nombre = ok && !a.hechaNombre.isEmpty() ? a.hechaNombre : hay ? a.rutina : "Elige tu rutina";
        float sep = 6 * d, cada = 0, mejor = 0;
        List<String> l = new ArrayList<>();
        for (int n = 1; n <= 3; n++) {
            List<String> t = renglones(nombre, n);
            if (t.isEmpty()) t.add("HOY");
            float alto = Math.min(44 * d, (libre - sep * (t.size() - 1)) / t.size()), chica = alto;
            for (String z : t) chica = Math.min(chica, k.altoQueCabe(z, x1 - x0));
            if (chica > mejor * 1.12f) {
                mejor = chica;
                l = t;
                cada = alto;
            }
        }
        for (String s : l) y += k.letrero(s, x0, y, x1 - x0, cada, tinta, !ok) + sep;

        // lado derecho: racha y semana
        k.llena(der, TINTA);
        float dx0 = parte + hueco + 9 * d, dx1 = w - m - 11 * d, dy = m + medio + 5 * d;
        dy += k.rotulo("Racha", dx0, dy, tam, ORO, TINTA) + 8 * d;
        float pie = h - m - corte - 5 * d;
        String t = ok ? a.hechos + " de " + a.meta + " esta semana" : a.racha > 0 ? "Se rompe en " + a.horas + " h" : a.hechos + " de " + a.meta + " esta semana";
        if (!bajo) k.renglon(t, dx0 - sesgo * 0.75f, pie, tp, dx1 - dx0 + sesgo * 0.75f, BLANCO);
        float hs = Math.max(11 * d, Math.min(18 * d, h * 0.095f)), ys = pie - (bajo ? 0 : tp + 5 * d) - hs;
        k.semana(a, dx0 - sesgo * 0.6f, ys, dx1 - dx0 + sesgo * 0.6f, hs, ORO, 0xFF343744, BLANCO, TINTA);
        float alto = ys - 8 * d - dy;
        String n = String.valueOf(a.racha);
        float uso = Math.min(alto, (dx1 - dx0) * 0.8f);
        k.letrero(n, dx0, dy + (alto - uso) / 2, n.length() == 1 ? Math.min(dx1 - dx0, uso * 1.45f) : dx1 - dx0, uso, BLANCO, false);
        return b;
    }
}
