package padroesestruturais.proxy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ServidorProxyTest {

    @BeforeEach
    void setUp() {
        // Popula o BD antes de cada teste
        BDCorporativo.addServidor(new ServidorReal(1, "ServidorWeb", "DataCenter-SP", "LOG_CRITICO_001", "LOG_ACESSO_001"));
        BDCorporativo.addServidor(new ServidorReal(2, "ServidorDB", "DataCenter-RJ", "LOG_CRITICO_002", "LOG_ACESSO_002"));
    }

    @Test
    void deveRetornarStatusPublicoParaQualquerAnalista() {
        // Proxy é criado, mas o ServidorReal só é carregado aqui (Lazy Loading)
        IServidor proxy = new ServidorProxy(1);
        AnalistaSeguranca analistaComum = new AnalistaSeguranca("Joao", false);

        List<String> status = proxy.obterStatusPublico();

        assertEquals(Arrays.asList("ServidorWeb", "DataCenter-SP"), status);
    }

    @Test
    void deveRetornarLogsParaAnalistaAdministrador() {
        IServidor proxy = new ServidorProxy(1);
        AnalistaSeguranca admin = new AnalistaSeguranca("Maria", true);

        List<String> logs = proxy.obterLogsAuditoria(admin);

        assertEquals(Arrays.asList("LOG_CRITICO_001", "LOG_ACESSO_001"), logs);
    }

    @Test
    void deveBloquearAcessoAosLogsParaAnalistaNaoAdministrador() {
        IServidor proxy = new ServidorProxy(1);
        AnalistaSeguranca analistaComum = new AnalistaSeguranca("Joao", false);

        // Deve lançar exceção ao tentar acessar logs sem ser admin
        assertThrows(IllegalArgumentException.class, () -> {
            proxy.obterLogsAuditoria(analistaComum);
        });
    }
}