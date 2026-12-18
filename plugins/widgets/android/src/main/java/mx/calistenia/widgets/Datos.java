package mx.calistenia.widgets;

import java.text.Normalizer;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Lo que la app le pasa a los widgets. La app manda fechas y no textos ya hechos,
 * para que el widget siga diciendo la verdad aunque pasen días sin abrirla.
 */
final class Datos {

    int acento = 0xFF1F47FF;
    int racha = 0;
    int meta = 4;
    int hechos = 0;
    int hoyEs = 0; // 0 lunes … 6 domingo
    int horas = 0; // las que le quedan al día
    boolean cumplio = false;
    final boolean[] semana = new boolean[7];
    String rutina = "";
    int ejercicios = 0;
    int series = 0;
    int minutos = 0;
    String hechaNombre = "";
    int hechaSeries = 0;
    int hechaKg = 0;
    int hechaMin = 0;

    static String clave(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    static Datos leer(String json, Calendar ahora) {
        Datos x = new Datos();
        String hoy = clave(ahora);
        Calendar ayerC = (Calendar) ahora.clone();
        ayerC.add(Calendar.DAY_OF_MONTH, -1);
        String ayer = clave(ayerC);
        x.horas = 24 - ahora.get(Calendar.HOUR_OF_DAY);
        x.hoyEs = (ahora.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        try {
            JSONObject o = new JSONObject(json == null || json.isEmpty() ? "{}" : json);
            String a = o.optString("acc", "");
            if (a.matches("#[0-9a-fA-F]{6}")) x.acento = 0xFF000000 | Integer.parseInt(a.substring(1), 16);
            x.meta = Math.max(1, Math.min(7, o.optInt("g", 4)));

            JSONObject q = o.optJSONObject("q");
            if (q != null) {
                String ultimo = q.optString("k", "");
                if (ultimo.equals(hoy) || ultimo.equals(ayer)) x.racha = Math.max(0, q.optInt("n", 0));
            }

            Set<String> dias = new HashSet<>();
            JSONArray d = o.optJSONArray("d");
            if (d != null) for (int i = 0; i < d.length(); i++) dias.add(d.optString(i));
            x.cumplio = dias.contains(hoy);
            Calendar l = (Calendar) ahora.clone();
            l.add(Calendar.DAY_OF_MONTH, -x.hoyEs);
            for (int i = 0; i < 7; i++) {
                x.semana[i] = dias.contains(clave(l));
                if (x.semana[i]) x.hechos++;
                l.add(Calendar.DAY_OF_MONTH, 1);
            }

            JSONObject r = o.optJSONObject("r");
            if (r != null) {
                x.rutina = r.optString("n", "");
                x.ejercicios = r.optInt("e", 0);
                x.series = r.optInt("s", 0);
                x.minutos = r.optInt("m", 0);
            }
            JSONObject h = o.optJSONObject("h");
            if (h != null && hoy.equals(h.optString("k", ""))) {
                x.hechaNombre = h.optString("n", "");
                x.hechaSeries = h.optInt("s", 0);
                x.hechaKg = h.optInt("kg", 0);
                x.hechaMin = h.optInt("m", 0);
            }
        } catch (Exception e) {
            // datos rotos: el widget se queda en ceros y se arregla al abrir la app
        }
        return x;
    }

    /** Deja solo letras que la tipografía del letrero tiene. */
    static String limpiar(String t) {
        String s = Normalizer.normalize(t == null ? "" : t, Normalizer.Form.NFC).toUpperCase(new Locale("es", "MX"));
        return s.replaceAll("[^A-ZÑÁÉÍÓÚÜ0-9 .,:;·/×+\\-–%°()¡!¿?'&#]", " ").replaceAll("\\s+", " ").trim();
    }
}
