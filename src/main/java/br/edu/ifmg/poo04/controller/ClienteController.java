package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.repository.Repository;

import java.util.ArrayList;

public class ClienteController {
    private Repository<Cliente> repository;

    //Construtor recebe o repository por injeção de dependência
    public ClienteController(Repository<Cliente> repository) {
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

    /*
    Altera o cliente chamando o metodo alterar do repository (true se encontrou e alterou)
    Recebe o objeto ja modificado pela visao e o envia para o repository gravar.
    Com ArrayList, mudar o objeto com os setters ja bastava, pois a visao recebia o MESMO objeto que estava na lista.
    Com MySQL, o buscar devolve um objeto NOVO montado a partir do banco: os setters mudam so essa copia,
    por isso a alteracao precisa ser enviada explicitamente ao repository (que faz o UPDATE)
    O id usado e o do proprio objeto, assim nao tem como o id e o objeto ficarem diferentes
    */
    public boolean alterar(Cliente cliente) {
        return repository.alterar(cliente.getId(), cliente);
    }

    //adiciona um cliente chamando o metodo adicionar do repository.
    public void adicionar(int id, String nome, String telefone) {
        //O formato do telefone já chega validado pela visão (Utilitarios.lerTelefone)
        Cliente cliente = new Cliente(id, nome, telefone); //como o metodo adicionar espera um objeto Cliente, primeiro eu crio o cliente através do model Cliente
        repository.adicionar(cliente);
    }
}
