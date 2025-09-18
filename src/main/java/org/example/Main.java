package org.example;

import org.example.dao.*;
import org.example.model.*;

import java.io.BufferedReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Menu();
    }

    private static void Menu() {
        int opcao = 0;
        do {
            System.out.println("===Sistema de Gestão de Almoxarifado Industrial===");
            System.out.println("\n1. Cadastrar Fornecedor");
            System.out.println("2. Cadastrar Material");
            System.out.println("3. Registrar Nota de Entrada");
            System.out.println("4. Criar Requisição de Material");
            System.out.println("5. Atender Requisição");
            System.out.println("0. Sair");
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
                case 1: {
                    cadastrarFornecedor();
                    break;
                }
                case 2: {
                    cadastrarMaterial();
                    break;
                }
                case 3: {
                    registrarNota();
                    break;
                }
                case 4: {
                    criarRequisicao();
                    break;
                }
                case 5: {
                    atenderRequisicao();
                    break;
                }
                case 0: {
                    System.out.println("\nSaindo do sistema...\n");
                    break;
                }
                default: {
                    System.out.println("\nValor inválido, tente novamente!\n");
                }
            }

        } while (opcao != 0);
    }

    private static void atenderRequisicao() {
        RequisicaoDAO requisicaoDAO = new RequisicaoDAO();
        RequisicaoItemDAO requisicaoItemDAO = new RequisicaoItemDAO();
        MaterialDAO materialDAO = new MaterialDAO();
        List<Integer> idsRequisicao = new ArrayList<>();

        System.out.println("--Atender Requisição--");

        List<Requisicao> requisicaos = requisicaoDAO.listarRequisicaoPorStatus("PENDENTE");
        for (Requisicao r : requisicaos) {
            System.out.println("\n--------------REQUISIÇÕES--------------");
            System.out.println(r);
            System.out.println("----------------------------------------");

            idsRequisicao.add(r.getId());
        }

        System.out.println("Informe o ID da Requisição que deseja atender: ");
        int idRequisicao = sc.nextInt();
        sc.nextLine();

        if(idsRequisicao.contains(idRequisicao)){
           List<Integer> materias = requisicaoItemDAO.buscarIdMaterial(idRequisicao);

           for(Integer i : materias){
               double estoque = materialDAO.buscarEstoquePorId(i);
               double quantidade = requisicaoItemDAO.buscarQuantidadePorId(idRequisicao);

               if(quantidade > estoque) {
                   System.err.println("\nEstoque insuficiente!\n");
                   return;
               }
               double novoEstoque = estoque-quantidade;
               materialDAO.atualizarEstoque(novoEstoque, i);
           }

           requisicaoDAO.atualizarStatus("ATENDIDA", idRequisicao);

        }else{
            System.err.println("\nNão existe o ID informado na lista de Requisições!\n");
        }

    }

    private static void criarRequisicao() {
        List<Integer> idsMateriais = new ArrayList<>();
        MaterialDAO materialDAO = new MaterialDAO();
        RequisicaoDAO requisicaoDAO = new RequisicaoDAO();

        System.out.println("--Criar Requisição de Material--");
        System.out.println("Informe o Setor requisitante: ");
        String setor = sc.nextLine();

        List<Material> materiais = materialDAO.listarMateriais();

        for (Material m : materiais) {
            System.out.println("\n--------------MATERIAIS--------------");
            System.out.println(m);
            System.out.println("-------------------------------------");

            idsMateriais.add(m.getId());
        }

        System.out.println("Informe o ID do Material que deseja: ");
        int idMaterial = sc.nextInt();
        sc.nextLine();

        int indiceMaterial = idsMateriais.indexOf(idMaterial);
        materiais.remove(indiceMaterial);


        if (!setor.isEmpty() && idMaterial > 0) {

            if (idsMateriais.contains(idMaterial)) {
                System.out.println("Informe a quantidade necessária: ");
                double quantidade = sc.nextDouble();
                double estoqueMaterial = materialDAO.buscarEstoquePorId(idMaterial);

                if (quantidade > estoqueMaterial || quantidade <= 0) {
                    System.err.println("\nEstoque insuficiente!\n");
                } else {
                    Requisicao requisicao = new Requisicao(setor, LocalDate.now(), "PENDENTE");
                    requisicaoDAO.cadastrarRequisicao(requisicao);

                    associarMateraisARequisicao(idMaterial, quantidade);

                    System.out.println("Deseja adicionar mais um material à Requisição?");
                    System.out.println("1. SIM");
                    System.out.println("0. NÃO");
                    int opcao = sc.nextInt();
                    sc.nextLine();

                    while (opcao != 0) {
                        for (Material m : materiais) {
                            System.out.println("\n--------------MATERIAIS--------------");
                            System.out.println(m);
                            System.out.println("-------------------------------------");

                            idsMateriais.add(m.getId());
                        }

                        System.out.println("Informe o ID do Material que deseja: ");
                        idMaterial = sc.nextInt();
                        sc.nextLine();

                        if (idsMateriais.contains(idMaterial)) {
                            System.out.println("Informe a quantidade necessária: ");
                            quantidade = sc.nextDouble();
                            estoqueMaterial = materialDAO.buscarEstoquePorId(idMaterial);

                            if (quantidade > estoqueMaterial || quantidade <= 0) {
                                System.err.println("\nEstoque insuficiente!\n");
                            } else {

                                associarMateraisARequisicao(idMaterial, quantidade);

                                System.out.println("Deseja adicionar mais um material à Requisição?");
                                System.out.println("1. SIM");
                                System.out.println("0. NÃO");
                                opcao = sc.nextInt();
                                sc.nextLine();
                            }

                        }else{
                            System.err.println("\nNão existe o ID informado na lista de Materiais!\n");
                        }
                    }

                }

            } else {
                System.err.println("\nNão existe o ID informado na lista de Materiais!\n");
            }
        } else {
            System.err.println("\nSetor e Materias são obrigatórios!\n");
        }
    }

    private static void associarMateraisARequisicao(int idMaterial, double quantidade) {
        RequisicaoDAO requisicaoDAO = new RequisicaoDAO();
        RequisicaoItemDAO requisicaoItemDAO = new RequisicaoItemDAO();
        MaterialDAO materialDAO = new MaterialDAO();

        int ultimoIdCadastrado = requisicaoDAO.buscarUltimoIdCadastrado();

        RequisicaoItem requisicaoItem = new RequisicaoItem(ultimoIdCadastrado, idMaterial, quantidade);
        requisicaoItemDAO.cadastrarRequisicaoItem(requisicaoItem);

        System.out.println("\nRequisição Item cadastrado com sucesso!\n");
    }


    private static void registrarNota() {
        FornecedorDAO fornecedorDAO = new FornecedorDAO();
        MaterialDAO materialDAO = new MaterialDAO();
        NotaEntradaDAO notaEntradaDAO = new NotaEntradaDAO();
        List<Integer> idsFornecedores = new ArrayList<>();
        List<Integer> idsMateriais = new ArrayList<>();

        System.out.println("--Registrar Nota--");

        for (Fornecedor f : fornecedorDAO.listarFornecedores()) {
            System.out.println("\n--------------FORNECEDOR--------------");
            System.out.println(f);
            System.out.println("-------------------------------------");

            idsFornecedores.add(f.getId());
        }

        System.out.println("Informe o ID do Forcedor que deseja: ");
        int idFornecedor = sc.nextInt();
        sc.nextLine();

        if (idsFornecedores.contains(idFornecedor)) {

            LocalDate dataEntrada = LocalDate.now();

            List<Material> materiais = materialDAO.listarMateriais();

            for (Material m : materiais) {
                System.out.println("\n--------------MATERIAIS--------------");
                System.out.println(m);
                System.out.println("-------------------------------------");

                idsMateriais.add(m.getId());
            }

            System.out.println("Informe o ID do Material que deseja: ");
            int idMaterial = sc.nextInt();
            sc.nextLine();

            int indiceMaterial = idsMateriais.indexOf(idMaterial);
            materiais.remove(indiceMaterial);

            System.out.println("Informe a quantidade que deseja adicionar: ");
            double quantidade = sc.nextDouble();

            if (idsMateriais.contains(idFornecedor) && quantidade > 0) {
                NotaEntrada notaEntrada = new NotaEntrada(idFornecedor, dataEntrada);
                notaEntradaDAO.cadastrarNotaEntrada(notaEntrada);

                associarMateraisANota(idMaterial, quantidade);

                System.out.println("Deseja adicionar mais um material à Nota?");
                System.out.println("1. SIM");
                System.out.println("0. NÃO");
                int opcao = sc.nextInt();
                sc.nextLine();

                while (opcao != 0) {
                    for (Material m : materiais) {
                        System.out.println("\n--------------MATERIAIS--------------");
                        System.out.println(m);
                        System.out.println("-------------------------------------");

                        idsMateriais.add(m.getId());
                    }

                    System.out.println("Informe o ID do Material que deseja: ");
                    idMaterial = sc.nextInt();
                    sc.nextLine();


                    System.out.println("Informe a quantidade que deseja adicionar: ");
                    quantidade = sc.nextDouble();

                    if (idsMateriais.contains(idFornecedor) && quantidade > 0) {

                        associarMateraisANota(idMaterial, quantidade);

                        System.out.println("Deseja adicionar mais um material à Nota?");
                        System.out.println("1. SIM");
                        System.out.println("0. NÃO");
                        opcao = sc.nextInt();
                        sc.nextLine();
                    } else {
                        System.err.println("\nEste ID não foi encontrado na lista / estoque insuficiente!\n");
                    }
                }

            } else {
                System.err.println("\nEste ID não foi encontrado na lista / estoque insuficiente!\n");
            }
        } else {
            System.err.println("\nEste ID não foi encontrado na lista de fornecedores!\n");
        }
    }

    private static void associarMateraisANota(int idMaterial, double quantidade) {
        NotaEntradaDAO notaEntradaDAO = new NotaEntradaDAO();
        NotaEntradaItemDAO notaEntradaItemDAO = new NotaEntradaItemDAO();
        MaterialDAO materialDAO = new MaterialDAO();

        int ultimoIdCadastrado = notaEntradaDAO.buscarUltimoIdCadastrado();
        double estoque = materialDAO.buscarEstoquePorId(idMaterial) + quantidade;

        NotaEntradaItem notaEntradaItem = new NotaEntradaItem(ultimoIdCadastrado, idMaterial, quantidade);
        notaEntradaItemDAO.cadastrarNotaEntradaItem(notaEntradaItem);
        materialDAO.atualizarEstoque(estoque, idMaterial);
        System.out.println("\nNota Entrada Item cadastrada com sucesso!\n");
    }


    private static void cadastrarMaterial() {
        MaterialDAO dao = new MaterialDAO();

        System.out.println("--Cadastrar Material--");
        System.out.println("Informe o nome do Material: ");
        String nome = sc.nextLine();

        System.out.println("Informe a Unidade de medida(kg, m, peça, etc.): ");
        String unidade = sc.nextLine();

        System.out.println("Informe a quantidade inicial em estoque: ");
        double estoque = sc.nextDouble();

        if (!nome.isEmpty() && !unidade.isEmpty() && estoque > 0) {
            boolean existe = dao.materialJaExistente(nome);
            if (!existe) {
                Material material = new Material(nome, unidade, estoque);
                dao.cadastrarMaterial(material);
            } else {
                System.err.println("\nMaterial já cadastrado!\n");
            }
        } else {
            System.err.println("\nNome, Unidade e Estoque são obrigatórios!\n");
        }
    }


    private static void cadastrarFornecedor() {
        FornecedorDAO dao = new FornecedorDAO();

        System.out.println("--Cadastrar Fornecedor--");
        System.out.println("Informe o nome do Fornecedor: ");
        String nome = sc.nextLine();

        System.out.println("Informe o CNPJ do Fornecedor: ");
        String cnpj = sc.nextLine();

        if (!nome.isEmpty() && !cnpj.isEmpty()) {
            boolean existe = dao.cnpjJaExistente(cnpj);
            if (!existe) {
                Fornecedor fornecedor = new Fornecedor(nome, cnpj);
                dao.cadastrarFornecedor(fornecedor);
            } else {
                System.err.println("\nCNPJ já cadastrado!\n");
            }
        } else {
            System.err.println("\nNome e CNPJ são obrigatórios!\n");
        }

    }
}