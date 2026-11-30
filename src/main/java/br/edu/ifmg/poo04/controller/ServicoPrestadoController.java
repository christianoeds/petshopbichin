package br.edu.ifmg.poo04.controller;

import br.edu.ifmg.poo04.exception.RegraNegocioException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.PetRepository;
import br.edu.ifmg.poo04.repository.ServicoRepository;
import br.edu.ifmg.poo04.service.ServicoPrestadoService;

import java.time.LocalDate;
import java.util.ArrayList;

public class ServicoPrestadoController {
    //Repository de pets, usado para buscar o pet que recebeu o serviço pelo id
    private PetRepository repositoryPet;
    //Repository de serviços, usado para buscar o serviço realizado pelo id
    private ServicoRepository repositoryServico;
    //Service de serviços prestados que o controller usa para acessar os dados
    private ServicoPrestadoService service;

    //Construtor recebe o service e os repositories por injeção de dependência (na mesma ordem do diagrama de classes)
    public ServicoPrestadoController(ServicoPrestadoService service, PetRepository repositoryPet, ServicoRepository repositoryServico) {
        this.service = service;
        this.repositoryPet = repositoryPet;
        this.repositoryServico = repositoryServico;
    }

    //Retorna o maior valor cobrado de um cliente chamando o metodo maiorValorPorCliente do service
    public double maiorValorPorCliente(Cliente cliente) {
        return service.maiorValorPorCliente(cliente);
    }

    //Remove um serviço prestado chamando o metodo remover do service
    public boolean removerServicoPrestado(int id) {
        return service.remover(id);
    }

    //Busca um serviço prestado pelo id chamando o metodo buscarPorId do service
    public ServicoPrestado buscar(int id) {
        return service.buscarPorId(id);
    }

    //Busca os pets que receberam serviços pelo nome do dono chamando o metodo buscarBichosPorNomeDono do service
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        return service.buscarBichosPorNomeDono(nomeDono);
    }

    //Busca os serviços prestados dentro de um período chamando o metodo buscarPorPeriodo do service
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return service.buscarPorPeriodo(dataInicio, dataFim);
    }

    /*
    Adiciona um serviço prestado a partir dos dados recebidos da visão
    A data já chega convertida para LocalDate pela visão
    O controller transforma os ids em objetos e monta o ServicoPrestado; quem decide se ele pode ser guardado e o service
    Se o service lancar a RegraNegocioException, o controller nao trata: apenas a repassa para a visao (throws),
    pois e a visao que sabe como avisar o usuario (mostrar na tela, abrir uma janela, etc.)
    */
    public void adicionar(int id, int idPet, int idServico, double valorCobrado, LocalDate data) throws RegraNegocioException {
        Pet pet         = repositoryPet.buscarPorId(idPet); //Transforma o id do pet no objeto Pet
        Servico servico = repositoryServico.buscarPorId(idServico); //Transforma o id do serviço no objeto Servico

        //O serviço prestado depende do pet e do serviço (agregação): se algum não existir, recusa com uma mensagem
        if (pet == null || servico == null) {
            throw new RegraNegocioException("Pet ou serviço não encontrado.");
        }

        ServicoPrestado sp = new ServicoPrestado(id, pet, servico, valorCobrado, data); //Cria o objeto ServicoPrestado
        service.adicionar(sp); //Envia ao service, que confere as regras e guarda (ou lanca a excecao, que sobe para a visao)
    }

    //Busca os serviços prestados de um cliente chamando o metodo buscarPorCliente do service
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return service.buscarPorCliente(cliente);
    }

    //Lista os serviços prestados chamando o metodo listar do service
    public ArrayList<ServicoPrestado> listar() {
        return service.listar();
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
