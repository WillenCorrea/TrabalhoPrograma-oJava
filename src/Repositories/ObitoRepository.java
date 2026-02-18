package Repositories;

import Entities.ObitoEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObitoRepository extends SQLiteBaseRepository {
    public void inserir(ObitoEntity obito) {
        String sql = "INSERT INTO obitos (cpf,data) VALUES (?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, obito.getCpfPaciente());
            pstmt.setString(2, obito.getData());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void atualizar(ObitoEntity obito) {
        String sql = "UPDATE obitos SET data = ? WHERE cpf = ?";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, obito.getData()); 
            pstmt.setString(2, obito.getCpfPaciente()); 
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void deletarPorCpf(String cpf) {
        String sql = "DELETE FROM obitos WHERE cpf = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cpf);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ObitoEntity buscarPorCpfPaciente(String cpf) {
        String sql = "SELECT cpf, data FROM obitos WHERE cpf = ?";
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new ObitoEntity(
                    rs.getString("cpf"),
                    rs.getString("data")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ObitoEntity> listarTodos() {
        List<ObitoEntity> lista = new ArrayList<>();
        String sql = "SELECT * FROM obitos";
        try (Connection conn = connect();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new ObitoEntity(
                    rs.getString("cpf"),
                    rs.getString("data")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

}