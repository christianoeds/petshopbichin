package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Especie;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;

public class PetController {
    //Repository de pets que o controller usa para acessar os dados
    private Repository<Pet> repository;
    //Repository de clientes, usado para buscar o dono do pet pelo id
    private Repository<Cliente> repositoryCliente;

    //Construtor recebe os repositories por injeção de dependência
    public PetController(Repository<Pet> repository, Repository<Cliente> repositoryCliente) {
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

    /*
    Altera o pet chamando o metodo alterar do repository (true se encontrou e alterou)
    Recebe o objeto ja modificado pela visao e o envia para o repository gravar.
    Com ArrayList, mudar o objeto com os setters ja bastava, pois a visao recebia o MESMO objeto que estava na lista.
    Com MySQL, o buscar devolve um objeto NOVO montado a partir do banco: os setters mudam so essa copia,
    por isso a alteracao precisa ser enviada explicitamente ao repository (que faz o UPDATE)
    O id usado e o do proprio objeto, assim nao tem como o id e o objeto ficarem diferentes
    */
    public boolean alterar(Pet pet) {
        return repository.alterar(pet.getId(), pet);
    }
}
