package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Cliente;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class ClienteRepository implements Repository<Cliente> {
    private ArrayList<Cliente> clientes;

    // Construtor da classe ClienteRepository inicia a lista de clientes
    public ClienteRepository() {
        this.clientes = new ArrayList<>();
    }

    //Adiciona o cliente na lista de clientes
    @Override
    public void adicionar(Cliente cliente) {
        this.clientes.add(cliente);
    }

    //Retorna o ArrayList de clientes
    @Override
    public ArrayList<Cliente> listar() {
        return this.clientes;
    }

    /*
    Altera um cliente: troca o cliente que tem o id informado pelo novo objeto recebido
    Percorre a lista pelo indice (e nao com foreach) porque precisa saber a POSICAO do cliente,
    ja que o metodo set do ArrayList substitui o elemento de uma posicao por outro
    */
    @Override
    public boolean alterar(int id, Cliente cliente) {
        for (int i = 0; i < clientes.size(); i++) { //Percorre a lista do indice 0 ate o ultimo
            if (clientes.get(i).getId() == id) { //Se o cliente dessa posicao tem o id procurado
                clientes.set(i, cliente); //Coloca o novo cliente no lugar do antigo, na mesma posicao
                return true; //Retorna true: encontrou e alterou
            }
        }
        return false; //Percorreu a lista toda e nao encontrou o id: nada foi alterado
    }

    //Busca um cliente pelo id
    @Override
    public Cliente buscarPorId(int id) {
        for(Cliente cliente : clientes) { //Percorre a lista de clientes com um foreach
            if(cliente.getId() == id) { // se o id do cliente for igual ao id passado como parametro
                return cliente; //retorna o cliente encontrado
            }
        }
        return null; //Retorna null caso o cliente não seja encontrado
    }

    //Remove um cliente pelo id
    @Override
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
