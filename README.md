# SisReserva (Projeto de LabBD)

Resumo
-----

Aplicação desktop em Java (Swing) para gerenciar reservas de salas, equipamentos e usuários. O ponto de entrada é a classe Main em src/Main.java.

Estrutura principal
------------------
- src/ - código-fonte Java organizado por pacotes (dao, model, service, ui, db).
- db/schema.sql - script SQL que cria o banco de dados reserva_db, tabelas, view e dados de exemplo.
- lib/ - pasta onde deve ficar o driver JDBC (MySQL Connector/J).

Pré-requisitos
--------------
- Java JDK 11+ instalado e variável JAVA_HOME configurada.
- MySQL (ou MariaDB) rodando localmente (o projeto usa MySQL por padrão).
- MySQL Connector/J (arquivo mysql-connector-java-*.jar) copiado para a pasta lib/.

Configuração do banco de dados
-----------------------------
1. Configure o MySQL (usuário/senha). O ConnectionFactory padrão está em src/db/ConnectionFactory.java com:

   - HOST: localhost
   - PORT: 3306
   - DATABASE: reserva_db
   - USER e PASSWORD: credenciais do MySQL (atualmente definidas no arquivo fonte).

2. Crie o esquema e dados de exemplo executando o script SQL:

bash
mysql -u root -p < db/schema.sql


Substitua root pelo usuário apropriado quando necessário. O arquivo db/schema.sql cria o banco reserva_db automaticamente.

Dependência JDBC
-----------------
Baixe o MySQL Connector/J (por exemplo mysql-connector-java-8.x.x.jar) e coloque o .jar dentro da pasta lib/. O ConnectionFactory procura o driver com.mysql.cj.jdbc.Driver.

Compilar e executar (linha de comando no Windows)
-----------------------------------------------
1. Crie a pasta de saída para as classes compiladas:

powershell
mkdir bin


2. Compile os fontes (exemplo que inclui os pacotes principais):

powershell
javac -d bin -cp "lib/*" src\*.java src\dao\*.java src\model\*.java src\service\*.java src\ui\*.java src\db\*.java


3. Execute a aplicação:

powershell
java -cp "bin;lib/*" Main


Observação: em sistemas UNIX (Linux/macOS) troque ; por : no classpath.

Como funciona o código (visão rápida)
-----------------------------------
- src/db/ConnectionFactory.java: cria e retorna conexões JDBC para o MySQL.
- src/dao/*: classes de acesso a dados (CRUD) para Usuario, Sala, Equipamento, Agendamento.
- src/service/*: lógica de negócio e validações; lança BusinessException para regras de negócio.
- src/ui/*: interface gráfica em Swing (MainFrame e painéis para cada entidade).
- src/Main.java: valida a conexão com o banco e inicializa a UI Swing.

Alterar credenciais ou parâmetros do banco
-----------------------------------------
Edite src/db/ConnectionFactory.java e ajuste as constantes HOST, PORT, DATABASE, USER e PASSWORD. Após alterar, recompile e execute novamente.

Problemas comuns
----------------
- Erro: driver MySQL não encontrado — verifique se o .jar do Connector/J está dentro de lib/ e se o classpath inclui lib/*.
- Erro de conexão recusada — verifique se o serviço MySQL está rodando e se as credenciais e porta estão corretas.

Próximos passos sugeridos
------------------------
- Externalizar as credenciais para um arquivo de configuração ou variáveis de ambiente (evitar deixar senha em código fonte).
- Converter o projeto para usar um sistema de build (Maven/Gradle) para gerenciar dependências automaticamente.

Licença
-------
Ver arquivo LICENSE no repositório.
