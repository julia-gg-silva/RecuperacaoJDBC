package org.example.dao;

import org.example.Conexao;
import org.example.model.NotaEntrada;

import java.lang.classfile.instruction.ReturnInstruction;
import java.sql.*;

public class NotaEntradaDAO {

    public void cadastrarNotaEntrada(NotaEntrada notaEntrada) {
        String sql = "INSERT INTO NotaEntrada (idFornecedor, dataEntrada) VALUES (?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notaEntrada.getIdFornecedor());
            stmt.setDate(2, Date.valueOf(notaEntrada.getDataEntrada()));

            stmt.executeUpdate();

            System.out.println("\nNota de entrada registrada com sucesso!\n");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int buscarUltimoIdCadastrado() {
        String sql = "SELECT id FROM NotaEntrada ORDER BY id DESC LIMIT 1;";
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
}
