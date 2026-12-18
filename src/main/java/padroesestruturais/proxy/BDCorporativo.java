package padroesestruturais.proxy;

import java.util.HashMap;
import java.util.Map;

public class BDCorporativo {
    private static Map<Integer, ServidorReal> servidores = new HashMap<>();

    public static ServidorReal getServidor(Integer idServidor) {
        return servidores.get(idServidor);
    }

    public static void addServidor(ServidorReal servidor) {
        servidores.put(servidor.getIdServidor(), servidor);
    }
}