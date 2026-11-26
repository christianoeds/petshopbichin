package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Servico;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class ServicoRepository {
    private ArrayList<Servico> servicos;

    public ServicoRepository() {
        this.servicos = new ArrayList<>();
    }

    public Servico buscarPorId(int id) {
        for(Servico servico : servicos) { //Percorre a lista de servico com um foreach
            if(servico.getId() == id) { // se o id do servico for igual ao id passado como parametro
                return servico; //retorna o servico encontrado
            }
        }
        return null; //Retorna null caso o servico não seja encontrado
    }

    public ArrayList<Servico> listar() {
        return this.servicos;
    }

    public void adicionar(Servico servico) {
        this.servicos.add(servico);
    }

    public boolean remover(int id) {
        Servico servico = buscarPorId(id); //Reaproveito o metodo busca por id já implementado
        if(servico != null) { //Se o servico é diferente de null, ou seja, se o servico for encontrado
            servicos.remove(servico);
            return true; //Retorna true se o servico for removido com sucesso
        }
        return false; //Retorna falso caso o servico não seja encontrado
    }

    /*
    Carrega os serviços a partir de um arquivo texto no formato: id;descricao;valor
    Se o arquivo não existir, a exceção é repassada para quem chamou o metodo decidir como avisar o usuário
    */
    public void carregarDados(String arquivo) throws FileNotFoundException {
        Scanner leitor = new Scanner(new File(arquivo)); //Abre o arquivo para leitura, igual ao Scanner do teclado

        leitor.nextLine(); //Lê a primeira linha (cabeçalho) e descarta

        while(leitor.hasNextLine()) { //Enquanto o arquivo tiver linhas para ler
            String linha     = leitor.nextLine(); //Lê a linha, ex.: 1;Banho;50.00
            String[] partes  = linha.split(";"); //Separa as colunas pelo ;

            int id           = Integer.parseInt(partes[0]); //Converte o id de texto para int
            String descricao = partes[1]; //Descrição do serviço
            double valor     = Double.parseDouble(partes[2]); //Valor do serviço convertido para double

            adicionar(new Servico(id, descricao, valor)); //Cria o servico e adiciona na lista
        }

        leitor.close(); //Fecha o arquivo
    }
}
