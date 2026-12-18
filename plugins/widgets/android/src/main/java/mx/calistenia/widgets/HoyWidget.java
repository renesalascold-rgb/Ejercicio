package mx.calistenia.widgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.RemoteViews;

public class HoyWidget extends WidgetBase {

    @Override
    int plano() {
        return R.layout.ejw_hoy;
    }

    @Override
    int anchoDp() {
        return 330;
    }

    @Override
    int altoDp() {
        return 170;
    }

    @Override
    Bitmap dibujo(Context c, Datos a, int w, int h, float den) {
        return Arte.hoy(c, a, w, h, den);
    }

    @Override
    void toques(Context c, RemoteViews v) {
        super.toques(c, v);
        v.setOnClickPendingIntent(R.id.ejw_entrenar, abrir(c, "entrenar", 2));
    }

    @Override
    String descripcion(Context c, Datos a) {
        String r = a.rutina.isEmpty() ? "Aún no eliges rutina. " : (a.cumplio ? "Hoy ya entrenaste. " : "Hoy toca " + a.rutina + ". ");
        return r + "Racha de " + a.racha + (a.racha == 1 ? " día. " : " días. ") + c.getString(R.string.ejw_abrir);
    }
}
