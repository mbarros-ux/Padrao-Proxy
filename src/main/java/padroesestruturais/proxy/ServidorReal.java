package padroesestruturais.proxy;

import java.util.Arrays;
import java.util.List;

public class ServidorReal implements IServidor {

    private Integer idServidor;
    private String nome;
    private String localizacao;
    private String logCritico;
    private String logAcesso;

    public ServidorReal(Integer idServidor) {
        this.idServidor = idServidor;
        ServidorReal objeto = BDCorporativo.getServidor(idServidor);
        this.nome = objeto.nome;
        this.localizacao = objeto.localizacao;
        this.logCritico = objeto.logCritico;
        this.logAcesso = objeto.logAcesso;
    }

    public ServidorReal(Integer idServidor, String nome, String localizacao, String logCritico, String logAcesso) {
        this.idServidor = idServidor;
        this.nome = nome;
        this.localizacao = localizacao;
        this.logCritico = logCritico;
        this.logAcesso = logAcesso;
    }

    public Integer getIdServidor() {
        return idServidor;
    }

    @Override
    public List<String> obterStatusPublico() {
        return Arrays.asList(this.nome, this.localizacao);
    }

    @Override
    public List<String> obterLogsAuditoria(AnalistaSeguranca analista) {
        return Arrays.asList(this.logCritico, this.logAcesso);
    }
}