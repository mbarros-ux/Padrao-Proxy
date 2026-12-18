# Padrão Proxy - Servidor de Dados Sensíveis

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![JUnit](https://img.shields.io/badge/JUnit-5-blue.svg)](https://junit.org/junit5/)

Implementação do padrão de projeto **Proxy** (Estrutural) em Java. O projeto demonstra como fornecer um substituto ou representante para outro objeto, a fim de controlar o acesso a ele. A implementação combina um **Proxy de Proteção** (controle de acesso baseado em permissões) com um **Proxy Virtual** (Lazy Loading para otimização de memória).

---

## Descrição e Intenção

**Definição (GoF):** Fornecer um objeto substituto ou representante para outro objeto, a fim de controlar o acesso a ele.

### O Problema (Acesso Direto e Desperdício de Recursos)
Em um ambiente corporativo, um servidor de dados sensíveis (que armazena logs de auditoria) não deve ser acessado diretamente por qualquer analista. Além disso, instanciar o objeto do servidor real pode ser uma operação cara (ex: abrir conexão com banco de dados). Se o cliente instanciar o servidor real diretamente, ele perde o controle de segurança e pode desperdiçar memória carregando objetos que nunca serão usados.

### A Solução
O padrão Proxy introduz o `ServidorProxy`, que implementa a mesma interface do `ServidorReal` (`IServidor`). O cliente interage apenas com o Proxy. 
1. **Controle de Acesso (Proteção):** O Proxy verifica se o `AnalistaSeguranca` é administrador antes de permitir o acesso aos logs.
2. **Lazy Loading (Virtual):** O Proxy adia a instanciação do `ServidorReal` (e a consequente busca no `BDCorporativo`) até o exato momento em que um método é invocado.

---

## Estrutura do Projeto

```text
src/
├── main/
│   └── padroesestruturais/proxy/
│       ├── IServidor.java              (Interface - Subject)
│       ├── ServidorReal.java           (Objeto Real - RealSubject)
│       ├── ServidorProxy.java          (O Substituto - Proxy)
│       ├── AnalistaSeguranca.java      (Cliente/Contexto de Acesso)
│       └── BDCorporativo.java          (Simulação de Banco de Dados)
│
└── test/
    └── padroesestruturais/proxy/
        └── ServidorProxyTest.java      (Casos de teste)

```

### Diagrama de Classes

O diagrama abaixo ilustra a relação-chave: o `ServidorProxy` e o `ServidorReal` implementam a mesma interface (`IServidor`). O Proxy mantém uma referência ao Objeto Real, que só é instanciado sob demanda.

```mermaid
classDiagram
    class IServidor {
        <<interface>>
        +obterStatusPublico() List~String~
        +obterLogsAuditoria(analista: AnalistaSeguranca) List~String~
    }

    class ServidorReal {
        -idServidor: Integer
        -nome: String
        -localizacao: String
        -logCritico: String
        -logAcesso: String
        +obterStatusPublico() List~String~
        +obterLogsAuditoria(analista: AnalistaSeguranca) List~String~
    }

    class ServidorProxy {
        -servidor: ServidorReal
        -idServidor: Integer
        +obterStatusPublico() List~String~
        +obterLogsAuditoria(analista: AnalistaSeguranca) List~String~
    }

    class AnalistaSeguranca {
        -nome: String
        -administrador: boolean
        +isAdministrador() boolean
    }

    class BDCorporativo {
        -servidores: Map~Integer, ServidorReal~
        +getServidor(id: Integer) ServidorReal
        +addServidor(s: ServidorReal)
    }

    IServidor <|.. ServidorReal : implementa
    IServidor <|.. ServidorProxy : implementa
    ServidorProxy --> ServidorReal : referencia (Lazy Loading)
    ServidorReal ..> BDCorporativo : consulta
    ServidorProxy ..> AnalistaSeguranca : valida permissão

  ```

### Análise Crítica: Vantagens e Pontos Cegos

É fundamental diferenciar os benefícios teóricos dos riscos práticos de implementação, especialmente em sistemas de alta concorrência.

#### Vantagens (Fatos)
* **Controle de Acesso Centralizado (Proxy de Proteção):** A lógica de autorização (verificar `isAdministrador()`) fica isolada no Proxy. O `ServidorReal` não precisa saber quem está pedindo os dados, mantendo o **Princípio da Responsabilidade Única (SRP)**.
* **Otimização de Memória (Proxy Virtual / Lazy Loading):** O objeto pesado (`ServidorReal`) e a consulta ao banco de dados (`BDCorporativo`) só ocorrem se o cliente realmente invocar um método. Se o cliente criar o Proxy e nunca usá-lo, nenhum recurso de backend é consumido.
* **Transparência para o Cliente:** Como o Proxy e o Objeto Real implementam a mesma interface (`IServidor`), o cliente pode trocar um pelo outro sem alterar seu próprio código.

#### Pontos Cegos e Contrapontos (Onde o padrão exige cuidado)
1. **Risco de Concorrência (Thread Safety no Lazy Loading):**
   * **Fato:** A implementação clássica de Lazy Loading usa um simples `if (this.servidor == null)`.
   * **Contraponto:** Em ambientes multithread (ex: servidores web), duas requisições podem passar pelo `if` simultaneamente, criando duas instâncias duplicadas do `ServidorReal` e desperdiçando memória. Em produção, é obrigatório usar **Double-Checked Locking** (sincronização) ou inicialização segura.
2. **Overhead de Performance:**
   * **Fato:** O Proxy adiciona uma camada extra de indireção.
   * **Contraponto:** Se a lógica de controle de acesso no Proxy for muito complexa (ex: consultar um servidor LDAP externo a cada chamada), o tempo de resposta da aplicação aumentará. O Proxy deve ser leve.

---

### Diferença Crucial: Proxy vs. Decorator vs. Adapter

Esta é a confusão mais comum, pois todos envolvem uma classe "embrulhando" outra.

| Característica | Padrão Proxy | Padrão Decorator | Padrão Adapter |
| :--- | :--- | :--- | :--- |
| **Intenção** | **Controlar o acesso** ao objeto real. | **Adicionar responsabilidades** (comportamento) ao objeto. | **Traduzir interfaces** incompatíveis. |
| **Criação do Objeto** | O Proxy geralmente **cria** ou gerencia o ciclo de vida do Objeto Real. | O Decorator **recebe** o objeto pronto via injeção (composição). | O Adapter **recebe** o objeto legado (Adaptee) que precisa ser traduzido. |
| **Interface** | Proxy e RealSubject têm a **mesma interface**. | Decorator e Componente têm a **mesma interface**. | Adapter e Adaptee têm **interfaces diferentes**. |
| **Exemplo** | Um Firewall que bloqueia IPs antes de chegar no servidor. | Um objeto `Arquivo` embrulhado em `Criptografia` e depois em `Compressão`. | Um adaptador que converte um log XML para o formato JSON do SIEM. |

---

### Testes

O projeto contém testes unitários (JUnit 5) que validam o comportamento dual do Proxy:
* **Lazy Loading:** O `ServidorReal` não é instanciado até que o primeiro método seja chamado.
* **Proxy de Proteção (Sucesso):** Analistas administradores conseguem acessar os logs de auditoria.
* **Proxy de Proteção (Falha):** Analistas não administradores recebem uma exceção (`IllegalArgumentException`) ao tentar acessar logs sensíveis, sem que o objeto real seja sequer consultado.

---

### Tecnologias Utilizadas

| Tecnologia | Versão | Finalidade no Projeto |
| :--- | :--- | :--- |
| **Java** | 21 | Linguagem de programação principal |
| **Maven** | 3.9+ | Gerenciamento de dependências e automação de build |
| **JUnit 5** | 5.9.x | Framework para execução dos testes unitários |
| **Draw.io / Mermaid** | Web | Criação e renderização dos diagramas UML |
