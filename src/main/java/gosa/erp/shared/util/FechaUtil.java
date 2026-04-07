package gosa.erp.shared.util;

import java.time.LocalDate;
import java.time.YearMonth;

public final class FechaUtil {

    private FechaUtil() {}

    public static LocalDate primerDiaDelMes(YearMonth mes) {
        return mes.atDay(1);
    }

    public static LocalDate ultimoDiaDelMes(YearMonth mes) {
        return mes.atEndOfMonth();
    }

    public static boolean esUltimoDiaDelMes() {
        LocalDate hoy = LocalDate.now();
        return hoy.equals(YearMonth.from(hoy).atEndOfMonth());
    }

    public static boolean esRangoValido(LocalDate inicio, LocalDate fin) {
        return !fin.isBefore(inicio);
    }
}
