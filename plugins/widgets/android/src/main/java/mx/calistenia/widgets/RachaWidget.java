package mx.calistenia.widgets;

import android.content.Context;
import android.graphics.Bitmap;

public class RachaWidget extends WidgetBase {

    @Override
    int plano() {
        return R.layout.ejw_racha;
    }

    @Override
    int anchoDp() {
        return 160;
    }

    @Override
    int altoDp() {
        return 170;
    }

    @Override
    Bitmap dibujo(Context c, Datos a, int w, int h, float den) {
        return Arte.racha(c, a, w, h, den);
    }

    @Override
    String descripcion(Context c, Datos a) {
        return "Racha de " + a.racha + (a.racha == 1 ? " día. " : " días. ") + (a.cumplio ? "Hoy ya cuenta. " : a.racha > 0 ? "Se rompe en " + a.horas + " horas. " : "") + c.getString(R.string.ejw_abrir);
    }
}
