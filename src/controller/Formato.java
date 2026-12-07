package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formato
{
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() { }

    public static String dataHora(LocalDateTime dataHora) {
        return dataHora == null ? "" : dataHora.format(DATA_HORA);
    }
}
