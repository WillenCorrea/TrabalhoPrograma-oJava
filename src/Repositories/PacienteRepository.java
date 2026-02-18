package Repositories;

import Entities.PacienteEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteRepository extends SQLiteBaseRepository {
    public void inserir(PacienteEntity paciente) {
        String sql = "INSERT INTO pacientes (nome, cpf, dataNasc, cidade, estado, foto) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, paciente.getNome());
            pstmt.setString(2, paciente.getCpf());
            pstmt.setString(3, paciente.getDataNasc());
            pstmt.setString(4, paciente.getCidade());
            pstmt.setString(5, paciente.getEstado());
            pstmt.setBytes(6, paciente.getFoto()); 
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao inserir paciente: " + e.getMessage());
        }
    }

    public void atualizar(PacienteEntity paciente) {
        String sql = "UPDATE pacientes SET nome = ?, dataNasc = ?, cidade = ?, estado = ?, foto = ? WHERE cpf = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paciente.getNome());
            pstmt.setString(2, paciente.getDataNasc());
            pstmt.setString(3, paciente.getCidade());
            pstmt.setString(4, paciente.getEstado());
            pstmt.setBytes(5, paciente.getFoto());
            pstmt.setString(6, paciente.getCpf());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deletarPorCpf(String cpf) {
        String sql = "DELETE FROM pacientes WHERE cpf = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cpf);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public PacienteEntity buscarPorCpf(String cpf) {
        String sql = "SELECT id, nome, cpf, dataNasc, cidade, estado, foto FROM pacientes WHERE cpf = ?";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new PacienteEntity(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("dataNasc"),
                    rs.getString("cidade"),
                    rs.getString("estado"),
                    rs.getBytes("foto") 
                );
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar paciente: " + e.getMessage());
        }
        return null;
    }

    public List<PacienteEntity> listarTodos() {
        List<PacienteEntity> lista = new ArrayList<>();
        String sql = "SELECT id, nome, cpf, dataNasc, cidade, estado, foto FROM pacientes";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             while (rs.next()) {
                lista.add(new PacienteEntity(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("dataNasc"),
                rs.getString("cidade"),
                rs.getString("estado"),
                rs.getBytes("foto")
            ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<String> listarNomes() {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT nome FROM pacientes order by nome";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             while (rs.next()) {
                lista.add(rs.getString("nome"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<PacienteEntity> buscarPorTermo(String termo) {
        List<PacienteEntity> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT p.id, p.nome, p.cpf, p.dataNasc, p.cidade, p.estado, p.foto " +
                    "FROM pacientes p " +
                    "LEFT JOIN testes t ON p.cpf = t.cpf " +
                    "LEFT JOIN obitos o ON p.cpf = o.cpf " +
                    "WHERE p.nome LIKE ? OR p.cpf LIKE ? OR p.dataNasc LIKE ? OR p.cidade LIKE ? OR p.estado LIKE ? " +
                    "OR t.data LIKE ? OR t.resultado LIKE ? OR o.data LIKE ?";

        String likeTermo = "%" + termo + "%";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 8; i++) {
                pstmt.setString(i, likeTermo);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                lista.add(new PacienteEntity(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("dataNasc"),
                    rs.getString("cidade"),
                    rs.getString("estado"),
                    rs.getBytes("foto")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}