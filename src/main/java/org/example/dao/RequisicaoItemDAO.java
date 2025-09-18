package org.example.dao;

import org.example.Conexao;
import org.example.model.NotaEntradaItem;
import org.example.model.RequisicaoItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RequisicaoItemDAO {

    public void cadastrarRequisicaoItem(RequisicaoItem requisicaoItem) {
        String sql = "INSERT INTO RequisicaoItem (idRequisicao, idMaterial, quantidade) VALUES (?,?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requisicaoItem.getIdRequisicao());
            stmt.setInt(2, requisicaoItem.getIdMaterial());
            stmt.setDouble(3, requisicaoItem.getQuantidade());

            stmt.executeUpdate();

        } catch (
                SQLException e) {
            e.printStackTrace();
        }
    }

    public double buscarQuantidadePorId(int id){
        String sql = " SELECT quantidade FROM RequisicaoItem WHERE idRequisicao = ?";
        double estoque = 0;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                estoque = rs.getDouble("quantidade");

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return estoque;
    }

    public List<Integer> buscarIdMaterial(int id){
        String sql = " SELECT idMaterial FROM RequisicaoItem WHERE idRequisicao = ?";
        List <Integer> idsMateriais = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idMaterial = rs.getInt("idMaterial");
                idsMateriais.add(idMaterial);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return idsMateriais;
    }
}
