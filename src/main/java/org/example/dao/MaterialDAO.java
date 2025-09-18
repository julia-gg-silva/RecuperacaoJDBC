package org.example.dao;

import org.example.Conexao;
import org.example.model.Fornecedor;
import org.example.model.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO {

    public void cadastrarMaterial(Material material) {
        String sql = "INSERT INTO Material (nome, unidade, estoque) VALUES (?,?,?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, material.getNome());
            stmt.setString(2, material.getUnidade());
            stmt.setDouble(3, material.getEstoque());

            stmt.executeUpdate();

            System.out.println("\nMaterial cadastrado com sucesso!\n");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean materialJaExistente(String nome) {
        String sql = "SELECT id, nome, unidade, estoque FROM Material WHERE nome = ?";
        boolean existe = false;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                existe = true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return existe;
    }

    public List<Material> listarMateriais() {
        String sql = "SELECT id, nome, unidade, estoque \n" +
                "FROM Material m\n" +
                "LEFT JOIN RequisicaoItem r\n" +
                "ON m.id = r.idMaterial";
        List<Material> materiais = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String unidade = rs.getString("unidade");
                double estoque = rs.getDouble("estoque");

                Material material = new Material(id, nome, unidade, estoque);
                materiais.add(material);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return materiais;
    }

    public Material buscarPorId(int idMaterial) {
        String sql = " SELECT id, nome, unidade, estoque FROM Material WHERE id = ?";
        Material material = null;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String unidade = rs.getString("unidade");
                double estoque = rs.getDouble("estoque");

                material = new Material(id, nome, unidade, estoque);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return material;
    }

    public double buscarEstoquePorId(int idMaterial) {
        String sql = " SELECT estoque FROM Material WHERE id = ?";
        double estoque = 0;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMaterial);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                estoque = rs.getDouble("estoque");

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return estoque;
    }

    public void atualizarEstoque(double quantidade, int id) {
        String sql = "UPDATE Material SET estoque = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, quantidade);
            stmt.setInt(2, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
