package padroesestruturais.proxy;

import java.util.List;

public interface IServidor {
    List<String> obterStatusPublico();
    List<String> obterLogsAuditoria(AnalistaSeguranca analista);
}