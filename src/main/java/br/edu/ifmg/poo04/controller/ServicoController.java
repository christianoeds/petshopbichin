package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Servico;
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

    //Adiciona um serviço a partir dos dados recebidos da visão
    public void adicionar(int id, String descricao, double valor) {
        Servico servico = new Servico(id, descricao, valor); //Cria o objeto Servico com os dados recebidos
        repository.adicionar(servico); //Envia o serviço para o repository guardar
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
