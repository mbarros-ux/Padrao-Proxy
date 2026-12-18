package padroesestruturais.proxy;

import java.util.List;

public class ServidorProxy implements IServidor {

    private ServidorReal servidor;
    private Integer idServidor;

    public ServidorProxy(Integer idServidor) {
        this.idServidor = idServidor;
    }

    @Override
    public List<String> obterStatusPublico() {
        // Lazy Loading: só carrega o servidor real se ainda não carregou
        if (this.servidor == null) {
            this.servidor = new ServidorReal(this.idServidor);
        }
        return this.servidor.obterStatusPublico();
    }

    @Override
    public List<String> obterLogsAuditoria(AnalistaSeguranca analista) {
        // CONTROLE DE ACESSO: só administrador pode ver logs
        if (!analista.isAdministrador()) {
            throw new IllegalArgumentException("Analista não autorizado a acessar logs");
        }
        if (this.servidor == null) {
            this.servidor = new ServidorReal(this.idServidor);
        }
        return this.servidor.obterLogsAuditoria(analista);
    }
}