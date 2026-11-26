package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Cliente;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class ClienteRepository {
    private ArrayList<Cliente> clientes;

    // Construtor da classe ClienteRepository inicia a lista de clientes
    public ClienteRepository() {
        this.clientes = new ArrayList<>();
    }

    //Adiciona o cliente na lista de clientes
    public void adicionar(Cliente cliente) {
        this.clientes.add(cliente);
    }

    //Retorna o ArrayList de clientes
    public ArrayList<Cliente> listar() {
        return this.clientes;
    }

    //Busca um cliente pelo id
    public Cliente buscarPorId(int id) {
        for(Cliente cliente : clientes) { //Percorre a lista de clientes com um foreach
            if(cliente.getId() == id) { // se o id do cliente for igual ao id passado como parametro
                return cliente; //retorna o cliente encontrado
            }
        }
        return null; //Retorna null caso o cliente não seja encontrado
    }

    //Remove um cliente pelo id
    public boolean remover(int id) {
        Cliente cliente = buscarPorId(id); //Reaproveito o metodo busca por id já implementado
        if(cliente != null) { //Se o cliente é diferente de null, ou seja, se o cliente for encontrado
            clientes.remove(cliente);
            return true; //Retorna true se o cliente for removido com sucesso
        }
        return false; //Retorna falso caso o cliente não seja encontrado
    }

    /*
    Carrega os clientes a partir de um arquivo texto no formato: id;nome;telefone
    Se o arquivo não existir, a exceção é repassada para quem chamou o metodo decidir como avisar o usuário
    */
    public void carregarDados(String arquivo) throws FileNotFoundException {
        Scanner leitor = new Scanner(new File(arquivo)); //Abre o arquivo para leitura, igual ao Scanner do teclado

        leitor.nextLine(); //Lê a primeira linha (cabeçalho) e descarta

        while(leitor.hasNextLine()) { //Enquanto o arquivo tiver linhas para ler
            String linha = leitor.nextLine(); //Lê a linha, ex.: 1;João da Silva;(37) 99988-9988
            String[] partes = linha.split(";"); //Separa as colunas pelo ;

            int id = Integer.parseInt(partes[0]); //Converte o id de texto para int
            String nome = partes[1]; //Nome do cliente
            String telefone = partes[2]; //Telefone do cliente

            adicionar(new Cliente(id, nome, telefone)); //Cria o cliente e adiciona na lista
        }

        leitor.close(); //Fecha o arquivo
    }
}
