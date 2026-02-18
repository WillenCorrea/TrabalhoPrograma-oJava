package Repositories;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class SQLiteBaseRepository {

    private static final String DB_FILE = "database.db";
    private static final String _STRING_CONEXAO_ = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar o driver SQLite: " + e.getMessage());
        }
    }


    public SQLiteBaseRepository() {
        inicializarBancoSeNecessario();
    }

    protected Connection connect() throws SQLException {
    Connection conn = DriverManager.getConnection(_STRING_CONEXAO_);
    try (Statement stmt = conn.createStatement()) {
        stmt.execute("PRAGMA foreign_keys = ON;");
    }
    return conn;
}

    private void inicializarBancoSeNecessario() {
        File dbFile = new File(DB_FILE);
        boolean bancoExiste = dbFile.exists();

        if (!bancoExiste) {
            try (Connection conn = connect();
                Statement stmt = conn.createStatement()) {

                stmt.execute("PRAGMA foreign_keys = ON;");

                System.out.println("Criando novo banco de dados e tabelas...");

                // Criação da tabela "Paciente"
                String criarTabelaPacientes = "CREATE TABLE IF NOT EXISTS pacientes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nome TEXT NOT NULL," +
                    "cpf TEXT NOT NULL UNIQUE," +
                    "dataNasc TEXT NOT NULL," +
                    "estado TEXT NOT NULL," +
                    "cidade TEXT NOT NULL," +
                    "foto BLOB" +
                ");";
                // Criação da tabela "Testes"
                String criarTabelaTestes = "CREATE TABLE IF NOT EXISTS testes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "data TEXT NOT NULL," +
                    "cpf TEXT NOT NULL," +
                    "resultado TEXT NOT NULL," +
                    "FOREIGN KEY (cpf) REFERENCES pacientes(cpf) ON DELETE CASCADE" +
                ");";
                // Criação da tabela "Obitos"
                String criarTabelaObitos = "CREATE TABLE IF NOT EXISTS obitos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "cpf TEXT NOT NULL," +
                    "data TEXT NOT NULL," +
                    "FOREIGN KEY (cpf) REFERENCES pacientes(cpf) ON DELETE CASCADE" +
                ");";

                stmt.execute(criarTabelaPacientes);
                stmt.execute(criarTabelaTestes);
                stmt.execute(criarTabelaObitos);

            } catch (SQLException e) {
                System.err.println("Erro ao inicializar o banco de dados: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
