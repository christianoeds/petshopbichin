package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.PetRepository;
import br.edu.ifmg.poo04.repository.ServicoPrestadoRepository;
import br.edu.ifmg.poo04.repository.ServicoRepository;

import java.time.LocalDate;
import java.util.ArrayList;

public class ServicoPrestadoController {
    //Repository de pets, usado para buscar o pet que recebeu o serviço pelo id
    private PetRepository repositoryPet;
    //Repository de serviços, usado para buscar o serviço realizado pelo id
    private ServicoRepository repositoryServico;
    //Repository de serviços prestados que o controller usa para acessar os dados
    private ServicoPrestadoRepository repository;

    //Construtor recebe os repositories por injeção de dependência (na mesma ordem do diagrama de classes)
    public ServicoPrestadoController(ServicoPrestadoRepository repository, PetRepository repositoryPet, ServicoRepository repositoryServico) {
        this.repository = repository;
        this.repositoryPet = repositoryPet;
        this.repositoryServico = repositoryServico;
    }

    //Retorna o maior valor cobrado de um cliente chamando o metodo maiorValorPorCliente do repository
    public double maiorValorPorCliente(Cliente cliente) {
        return repository.maiorValorPorCliente(cliente);
    }

    //Remove um serviço prestado chamando o metodo remover do repository
    public boolean removerServicoPrestado(int id) {
        return repository.remover(id);
    }

    //Busca um serviço prestado pelo id chamando o metodo buscarPorId do repository
    public ServicoPrestado buscar(int id) {
        return repository.buscarPorId(id);
    }

    //Busca os pets que receberam serviços pelo nome do dono chamando o metodo buscarBichosPorNomeDono do repository
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        return repository.buscarBichosPorNomeDono(nomeDono);
    }

    //Busca os serviços prestados dentro de um período chamando o metodo buscarPorPeriodo do repository
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return repository.buscarPorPeriodo(dataInicio, dataFim);
    }

    /*
    Adiciona um serviço prestado a partir dos dados recebidos da visão
    A data já chega convertida para LocalDate pela visão
    */
    public void adicionar(int id, int idPet, int idServico, double valorCobrado, LocalDate data) {
        Pet pet         = repositoryPet.buscarPorId(idPet); //Transforma o id do pet no objeto Pet
        Servico servico = repositoryServico.buscarPorId(idServico); //Transforma o id do serviço no objeto Servico

        //Só cria o serviço prestado se o pet e o serviço existirem, pois ele depende dos dois (agregação)
        if (pet != null && servico != null) {
            ServicoPrestado sp = new ServicoPrestado(id, pet, servico, valorCobrado, data); //Cria o objeto ServicoPrestado
            repository.adicionar(sp); //Envia o serviço prestado para o repository guardar
        }
    }

    //Busca os serviços prestados de um cliente chamando o metodo buscarPorCliente do repository
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return repository.buscarPorCliente(cliente);
    }

    //Lista os serviços prestados chamando o metodo listar do repository
    public ArrayList<ServicoPrestado> listar() {
        return repository.listar();
    }

    /*
    Busca um pet pelo id, usado pela visão para confirmar o pet antes de cadastrar o serviço prestado
    Fica aqui porque a tela de serviços prestados não recebe o PetController (conforme o diagrama)
    */
    public Pet buscarPet(int idPet) {
        return repositoryPet.buscarPorId(idPet);
    }

    /*
    Busca um serviço pelo id, usado pela visão para mostrar a descrição e o valor de tabela
    antes do usuário digitar o valor cobrado (regra do enunciado)
    */
    public Servico buscarServico(int idServico) {
        return repositoryServico.buscarPorId(idServico);
    }
}
