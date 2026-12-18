package mx.calistenia.widgets;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Puente entre la app (www/index.html) y los widgets de la pantalla de inicio.
 * Desde la app: Capacitor.Plugins.EjercicioWidgets.actualizar({ datos }), .poner({ cual }), .accion()
 */
@CapacitorPlugin(name = "EjercicioWidgets")
public class EjercicioWidgetsPlugin extends Plugin {

    /** Guarda lo que muestran los widgets y los vuelve a dibujar. */
    @PluginMethod
    public void actualizar(PluginCall call) {
        String datos = call.getString("datos");
        if (datos == null) {
            call.reject("Faltan los datos");
            return;
        }
        Context c = getContext().getApplicationContext();
        WidgetBase.guardar(c, datos);
        try {
            WidgetBase.pintarTodos(c);
            call.resolve();
        } catch (Exception e) {
            call.reject("No se pudieron dibujar los widgets", e);
        }
    }

    /** Le pide al sistema poner un widget en la pantalla de inicio (Android 8 o más nuevo). */
    @PluginMethod
    public void poner(PluginCall call) {
        JSObject r = new JSObject();
        boolean ok = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AppWidgetManager m = AppWidgetManager.getInstance(getContext());
            Class<?> k = "racha".equals(call.getString("cual")) ? RachaWidget.class : HoyWidget.class;
            if (m != null && m.isRequestPinAppWidgetSupported()) ok = m.requestPinAppWidget(new ComponentName(getContext(), k), null, null);
        }
        r.put("ok", ok);
        call.resolve(r);
    }

    /** Qué tocó la persona en el widget para abrir la app: "entrenar", "abrir" o vacío. */
    @PluginMethod
    public void accion(PluginCall call) {
        JSObject r = new JSObject();
        r.put("a", tomar(getActivity().getIntent()));
        call.resolve(r);
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        String a = tomar(intent);
        if (a.isEmpty()) return;
        JSObject r = new JSObject();
        r.put("a", a);
        notifyListeners("accion", r, true);
    }

    /** Lee la acción una sola vez, para que no se repita al volver a la app desde recientes. */
    private static String tomar(Intent i) {
        Uri u = i == null ? null : i.getData();
        if (u == null || !"ejercicio".equals(u.getScheme())) return "";
        boolean deRecientes = (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0;
        String a = u.getHost();
        i.setData(null);
        return deRecientes || a == null ? "" : a;
    }
}
