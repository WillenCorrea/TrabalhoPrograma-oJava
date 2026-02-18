# Sistema de Pacientes

Sistema desktop Java (JavaFX + SQLite) para gerenciamento de pacientes, testes e óbitos. Este projeto segue uma arquitetura limpa, com pacotes organizados para entidades, repositórios, serviços e interface gráfica.

---

## 📋 Requisitos

- **Java JDK 24**  
  [Download oficial - Adoptium](https://adoptium.net/en-GB/download/)  
  [Download direto (Windows)](https://github.com/adoptium/temurin24-binaries/releases/download/jdk-24.0.1%2B9/OpenJDK24U-jdk_x64_windows_hotspot_24.0.1_9.zip)

- **Apache Maven 3.9+**  
  [Download oficial](https://maven.apache.org/)  
  [Download direto (ZIP)](https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip)

---

## ⚙️ Configuração

### Variáveis de ambiente (Windows)

```cmd
set JAVA_HOME=<caminho_para_o_jdk>
set PATH=%JAVA_HOME%\bin;%PATH%

set MAVEN_HOME=<caminho_para_o_maven>
set PATH=%MAVEN_HOME%\bin;%PATH%

🚀 Como executar o projeto

Compile e empacote com dependências:

mvn -s maven-settings.xml clean package

Executar diretamente com Maven

mvn -s maven-settings.xml clean javafx:run

📌 Funcionalidades


✅ Cadastro de Pacientes
Inserção com dados pessoais e foto

Salvamento em banco de dados SQLite

Importação de TXT/BIN

✅ Registro de Testes

Associados aos pacientes

Com resultado (positivo/negativo) e data

✅ Registro de Óbitos

Associados a pacientes

Data do falecimento

✅ Pesquisa de Pacientes

Interface com barra de busca

Lista com status visual (saudável, testado, falecido)

✅ Estatísticas Visuais

Gráfico de pizza com resumo atual

Texto rotativo informativo

✅ Importação e Exportação

TXT: Pacientes, Testes, Óbitos

BIN: Pacientes (completo)

CSV: Estatísticas mensais

✅ Tela Splash
Exibição de imagem e barra de carregamento animada

✅ Janela "Sobre"
Exibe versão, autor, tecnologias e escopo do sistema

🗂 Estrutura de Diretórios

SistemaPacientes/
├── src/
│   ├── Main.java
│   ├── Entities/
│   │   ├── PacienteEntity.java
│   │   ├── TesteEntity.java
│   │   └── ObitoEntity.java
│   ├── Repositories/
│   │   ├── PacienteRepository.java
│   │   ├── TesteRepository.java
│   │   ├── SQLiteBaseRepository.java
│   │   └── ObitoRepository.java
│   ├── Services/
│   │   └── SistemaService.java
│   ├── Utils/
│   │   └── JanelaUtils.java
│   └── Views/
│       ├── TelaPrincipal.java
│       ├── TelaInserirPaciente.java
│       ├── TelaInserirTeste.java
│       ├── TelaInserirObito.java
│       ├── TelaPesquisarPacientes.java
│       └── TelaSplash.java
├── assets/
│   ├── splash.png
│   ├── inserir.png
│   ├── importar.png
│   ├── exportar.png
│   └── menu.png
│   └── deletar.png
│   └── semfoto.png
│   └── icone.png
│   └── salvar.png
├── dist/
├── build/
├── pom.xml
└── maven-settings.xml

## 📦 Dependência JDBC do SQLite

- Driver usado: [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)
- Versão: 3.49.1.0
- O Maven gerencia automaticamente essa dependência no pom.xml:

xml
<dependency>
  <groupId>org.xerial</groupId>
  <artifactId>sqlite-jdbc</artifactId>
  <version>3.49.1.0</version>
</dependency>

📘 Licença
Este projeto é de uso livre, inclusive para fins acadêmicos e comerciais, desde que seja feita a devida atribuição ao autor.

Autor: Willen Corrêa da Silva
Versão: 1.0
Tecnologias: JavaFX, SQLite
