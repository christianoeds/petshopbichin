package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoExterno;
import br.edu.ifmg.poo04.model.ServicoInterno;
import br.edu.ifmg.poo04.repository.ServicoRepository;

import java.util.ArrayList;

public class ServicoController {
    //Repository de serviços que o controller usa para acessar os dados
    private ServicoRepository repository;

    //Construtor recebe o repository por injeção de dependência
    public ServicoController(ServicoRepository repository) {
        this.repository = repository;
    }

    //Remove um serviço chamando o método remover do repository
    public boolean remover(int id) {
        return repository.remover(id);
    }

    /*
    Adiciona um serviço a partir dos dados recebidos da visão
    Recebe os dois dados extras (responsavel e valorTerceirizado), mas so um deles e usado, conforme o tipo:
    - responsavel (CRMV) nulo ou em branco: e um servico externo, criado com o valor do terceirizado
    - responsavel preenchido: e um servico interno, criado com o CRMV do veterinario
    O controller escolhe qual classe filha instanciar, pois Servico e abstrata e nao pode ser criada com new
    */
    public void adicionar(int id, String descricao, double valor, String responsavel, double valorTerceirizado) {
        /*
        O teste de null vem primeiro: se responsavel for null, o || ja da true e nao executa o isBlank()
        (chamar isBlank() em um null lancaria NullPointerException). isBlank considera vazio e texto so com espacos
        */
        if (responsavel == null || responsavel.isBlank()) {
            Servico servico = new ServicoExterno(id, descricao, valor, valorTerceirizado); //Variavel do tipo da mae recebendo um objeto da filha
            repository.adicionar(servico); //Envia o servico para o repository guardar
        } else {
            Servico servico = new ServicoInterno(id, descricao, valor, responsavel); //Variavel do tipo da mae recebendo um objeto da filha
            repository.adicionar(servico); //Envia o servico para o repository guardar
        }
    }

    //Lista os serviços chamando o método listar do repository
    public ArrayList<Servico> listar() {
        return repository.listar();
    }

    //Busca um serviço pelo id chamando o método buscarPorId do repository
    public Servico buscar(int id) {
        return repository.buscarPorId(id);
    }
}
