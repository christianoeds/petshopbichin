package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.repository.ClienteRepository;

import java.util.ArrayList;

public class ClienteController {
    private ClienteRepository repository;

    //Construtor recebe o repository por injeção de dependência
    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    //busca o cliente por id chamando o metodo buscar por id do repository
    public Cliente buscar(int id) {
        return repository.buscarPorId(id);
    }

    //lista os clientes chamando o metodo listar do repository
    public ArrayList<Cliente> listar() {
        return repository.listar();
    }

    //remove um cliente chamando o metodo remover do repository
    public boolean remover(int id) {
        return repository.remover(id);
    }

    //adiciona um cliente chamando o metodo adicionar do repository.
    public void adicionar(int id, String nome, String telefone) {
        //O formato do telefone já chega validado pela visão (Utilitarios.lerTelefone)
        Cliente cliente = new Cliente(id, nome, telefone); //como o metodo adicionar espera um objeto Cliente, primeiro eu crio o cliente através do model Cliente
        repository.adicionar(cliente);
    }
}
