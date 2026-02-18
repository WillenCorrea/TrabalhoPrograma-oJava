package Repositories;

import Entities.TesteEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TesteRepository extends SQLiteBaseRepository {
    public void inserir(TesteEntity teste) {
        String sql = "INSERT INTO testes (cpf,data,resultado) VALUES (?, ?, ?)";
        try (Connection conn = connect(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, teste.getCpfPaciente());
            pstmt.setString(2, teste.getData());
            pstmt.setString(3, teste.getResultado());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void atualizar(TesteEntity teste) {
        String sql = "UPDATE testes SET data = ?, resultado = ? WHERE cpf = ?";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, teste.getData());
            pstmt.setString(2, teste.getResultado()); 
            pstmt.setString(3, teste.getCpfPaciente()); 
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deletarPorCpf(String cpf) {
        String sql = "DELETE FROM testes WHERE cpf = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cpf);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public TesteEntity buscarPorCpfPaciente(String cpf) {
        String sql = "SELECT cpf, data, resultado FROM testes WHERE cpf = ?";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new TesteEntity(
                    rs.getString("cpf"),
                    rs.getString("data"),
                    rs.getString("resultado")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<TesteEntity> listarTodos() {
        List<TesteEntity> lista = new ArrayList<>();
        String sql = "SELECT * FROM testes";
        try (Connection conn = connect();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new TesteEntity(
                    rs.getString("cpf"),
                    rs.getString("data"),
                    rs.getString("resultado")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

}