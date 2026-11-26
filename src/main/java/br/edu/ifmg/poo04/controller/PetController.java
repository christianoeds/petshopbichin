package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Especie;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.repository.ClienteRepository;
import br.edu.ifmg.poo04.repository.PetRepository;

import java.time.LocalDate;
import java.util.ArrayList;

public class PetController {
    //Repository de pets que o controller usa para acessar os dados
    private PetRepository repository;
    //Repository de clientes, usado para buscar o dono do pet pelo id
    private ClienteRepository repositoryCliente;

    //Construtor recebe os repositories por injeção de dependência
    public PetController(PetRepository repository, ClienteRepository repositoryCliente) {
        this.repository = repository;
        this.repositoryCliente = repositoryCliente;
    }

    //Lista os pets chamando o metodo listar do repository
    public ArrayList<Pet> listar() {
        return repository.listar();
    }

    //Remove um pet chamando o metodo remover do repository
    public boolean remover(int id) {
        return repository.remover(id);
    }

    /*
    Adiciona um pet a partir dos dados recebidos da visão
    A data de nascimento já chega convertida para LocalDate pela visão
    */
    public void adicionar(int id, String nome, Especie especie, String raca, LocalDate nascimento, int idCliente) {
        Cliente cliente = repositoryCliente.buscarPorId(idCliente); //Transforma o id do dono no objeto Cliente

        //Só cria o pet se o dono existir, pois um pet não pode existir sem cliente (composição)
        if (cliente != null) {
            Pet pet = new Pet(id, nome, especie, raca, nascimento, cliente); //Cria o objeto Pet com o dono encontrado
            repository.adicionar(pet); //Envia o pet para o repository guardar
        }
    }

    //Busca um pet pelo id chamando o metodo buscarPorId do repository
    public Pet buscar(int id) {
        return repository.buscarPorId(id);
    }
}
