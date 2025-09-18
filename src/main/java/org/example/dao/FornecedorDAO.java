package org.example.dao;

import org.example.Conexao;
import org.example.model.Fornecedor;
import org.example.model.Requisicao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO {

    public void cadastrarFornecedor(Fornecedor fornecedor) {
        String sql = "INSERT INTO Fornecedor (nome, cnpj) VALUES (?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fornecedor.getNome());
            stmt.setString(2, fornecedor.getCnpj());

            stmt.executeUpdate();

            System.out.println("\nFornecedor cadastrado com sucesso!\n");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean cnpjJaExistente(String cnpj) {
        String sql = "SELECT id, nome, cnpj FROM Fornecedor WHERE cnpj = ?";
        boolean existe = false;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cnpj);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                existe = true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return existe;
    }

    public List<Fornecedor> listarFornecedores(){
        String sql = "SELECT id, nome, cnpj FROM Fornecedor";
        List<Fornecedor> fornecedores = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String cnpj = rs.getString("cnpj");

                Fornecedor fornecedor = new Fornecedor(id, nome, cnpj);
                fornecedores.add(fornecedor);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fornecedores;
    }
}
