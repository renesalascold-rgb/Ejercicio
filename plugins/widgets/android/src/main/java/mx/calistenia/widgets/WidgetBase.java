package mx.calistenia.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;
import java.util.Calendar;

/** Lo común de los widgets: de dónde salen los datos, de qué tamaño se dibujan y qué abren. */
public abstract class WidgetBase extends AppWidgetProvider {

    private static final String CAJON = "ejercicio-widgets";
    private static final int MAX_PX = 1400;

    static void guardar(Context c, String json) {
        c.getSharedPreferences(CAJON, Context.MODE_PRIVATE).edit().putString("datos", json).apply();
    }

    static Datos datos(Context c) {
        SharedPreferences s = c.getSharedPreferences(CAJON, Context.MODE_PRIVATE);
        return Datos.leer(s.getString("datos", "{}"), Calendar.getInstance());
    }

    static void pintarTodos(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        if (m == null) return;
        WidgetBase[] todos = { new HoyWidget(), new RachaWidget() };
        for (WidgetBase w : todos) {
            int[] ids = m.getAppWidgetIds(new ComponentName(c, w.getClass()));
            if (ids.length > 0) w.onUpdate(c, m, ids);
        }
    }

    abstract int plano();

    abstract int anchoDp();

    abstract int altoDp();

    abstract Bitmap dibujo(Context c, Datos a, int w, int h, float den);

    abstract String descripcion(Context c, Datos a);

    void toques(Context c, RemoteViews v) {
        v.setOnClickPendingIntent(R.id.ejw_dibujo, abrir(c, "abrir", 1));
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        Datos a = datos(c);
        for (int id : ids) pintar(c, m, id, a);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        super.onAppWidgetOptionsChanged(c, m, id, o);
        pintar(c, m, id, datos(c));
    }

    private void pintar(Context c, AppWidgetManager m, int id, Datos a) {
        Bundle o = m.getAppWidgetOptions(id);
        // en vertical el widget mide el ancho mínimo por el alto máximo
        int w = o == null ? 0 : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o == null ? 0 : o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        if (w < 60) w = anchoDp();
        if (h < 60) h = altoDp();
        float den = c.getResources().getDisplayMetrics().density;
        float mayor = Math.max(w, h) * den;
        if (mayor > MAX_PX) den *= MAX_PX / mayor;

        RemoteViews v = new RemoteViews(c.getPackageName(), plano());
        v.setImageViewBitmap(R.id.ejw_dibujo, dibujo(c, a, Math.round(w * den), Math.round(h * den), den));
        v.setContentDescription(android.R.id.background, descripcion(c, a));
        toques(c, v);
        m.updateAppWidget(id, v);
    }

    /** Abre la app. Con "entrenar" la app empieza directo el entrenamiento. */
    static PendingIntent abrir(Context c, String accion, int n) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (i == null) i = new Intent(Intent.ACTION_MAIN).setPackage(c.getPackageName());
        i.setData(Uri.parse("ejercicio://" + accion));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, n, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
