package org.example.dao;

import org.example.Conexao;
import org.example.model.NotaEntradaItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class NotaEntradaItemDAO {

    public void cadastrarNotaEntradaItem(NotaEntradaItem notaEntradaItem) {
        String sql = "INSERT INTO NotaEntradaItem (idNotaEntrada, idMaterial, quantidade) VALUES (?,?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notaEntradaItem.getIdNotaEntrada());
            stmt.setInt(2, notaEntradaItem.getIdMaterial());
            stmt.setDouble(3, notaEntradaItem.getQuantidade());

            stmt.executeUpdate();

        } catch (
                SQLException e) {
            e.printStackTrace();
        }
    }
}
