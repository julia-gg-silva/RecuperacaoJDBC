package org.example.dao;

import org.example.Conexao;
import org.example.model.NotaEntrada;
import org.example.model.Requisicao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RequisicaoDAO {
    public void cadastrarRequisicao(Requisicao requisicao) {
        String sql = "INSERT INTO Requisicao (setor, dataSolicitacao, status) VALUES (?,?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, requisicao.getSetor());
            stmt.setDate(2, Date.valueOf(requisicao.getDataSolicitacao()));
            stmt.setString(3, requisicao.getStatus());

            stmt.executeUpdate();

            System.out.println("\nRequisição registrada com sucesso!\n");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int buscarUltimoIdCadastrado() {
        String sql = "SELECT id FROM Requisicao ORDER BY id DESC LIMIT 1;";
        int id = 0;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if(rs.next()){
                id = rs.getInt("id");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    public List<Requisicao> listarRequisicaoPorStatus(String status){
        String sql = "SELECT id, setor, dataSolicitacao, status FROM Requisicao WHERE status = ?";
        List<Requisicao> requisicoes = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            ResultSet rs = stmt.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id");
                String setor = rs.getString("setor");
                LocalDate data = rs.getDate("dataSolicitacao").toLocalDate();
                String status1 = rs.getString("status");

                Requisicao requisicao = new Requisicao(id, setor, data, status1);
                requisicoes.add(requisicao);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requisicoes;
    }

    public void atualizarStatus(String status,int id) {
        String sql = "UPDATE Requisicao SET status = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, id);

            stmt.executeUpdate();

            System.out.println("\nRequisição Atendida com Sucesso!\n");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
