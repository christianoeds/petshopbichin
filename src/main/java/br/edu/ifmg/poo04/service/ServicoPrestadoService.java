package br.edu.ifmg.poo04.service;

import br.edu.ifmg.poo04.exception.RegraNegocioException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.ServicoPrestadoRepository;

import java.time.LocalDate;
import java.util.ArrayList;

/*
Camada de servico dos servicos prestados: concentra as regras de negocio em um unico lugar
(nao cadastrar servico prestado no passado e nao aceitar valor negativo)
Fica entre o controller e o repository: Controller -> Service -> Repository
Assim, as regras continuam valendo mesmo se a tela (cmd -> gui) ou o armazenamento (ArrayList -> MySQL) forem trocados
So os servicos prestados tem service, pois as outras classes (cliente, pet, servico) nao possuem regras de negocio
*/
public class ServicoPrestadoService {
    /*
    Repository de servicos prestados, acessado somente pelo service
    Como o controller nao recebe mais esse repository, nao existe outro caminho para cadastrar sem passar pelas regras
    */
    private ServicoPrestadoRepository repository;

    /*
    Construtor recebe o repository por injecao de dependencia
    O repository nao e criado aqui com new, pois precisa ser o mesmo objeto que o Main criou e preencheu com os dados do arquivo
    */
    public ServicoPrestadoService(ServicoPrestadoRepository repository) {
        this.repository = repository;
    }

    // METODOS DE REPASSE
    // Nao possuem regra de negocio: apenas chamam o metodo do repository e devolvem o resultado com o mesmo tipo

    //Lista os servicos prestados chamando o metodo listar do repository
    public ArrayList<ServicoPrestado> listar() {
        return repository.listar();
    }

    //Busca os servicos prestados dentro de um periodo chamando o metodo buscarPorPeriodo do repository
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return repository.buscarPorPeriodo(dataInicio, dataFim);
    }

    //Remove um servico prestado chamando o metodo remover do repository (true se encontrou e removeu)
    public boolean remover(int id) {
        return repository.remover(id);
    }

    //Busca os pets que receberam servicos pelo nome do dono chamando o metodo buscarBichosPorNomeDono do repository
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        return repository.buscarBichosPorNomeDono(nomeDono);
    }

    //Busca um servico prestado pelo id chamando o metodo buscarPorId do repository (null se nao encontrar)
    public ServicoPrestado buscarPorId(int id) {
        return repository.buscarPorId(id);
    }

    //Busca os servicos prestados de um cliente chamando o metodo buscarPorCliente do repository
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        return repository.buscarPorCliente(cliente);
    }

    //Retorna o maior valor cobrado de um cliente chamando o metodo maiorValorPorCliente do repository
    public double maiorValorPorCliente(Cliente cliente) {
        return repository.maiorValorPorCliente(cliente);
    }

    /*
    ========================================
    METODO COM REGRAS DE NEGOCIO
    ========================================
    Adiciona um servico prestado somente se ele respeitar as duas regras do petshop:
    1) A data nao pode estar no passado (a data de hoje e aceita)
    2) O valor cobrado nao pode ser negativo (valor 0 e aceito)
    Se alguma regra for violada, lanca uma RegraNegocioException com a mensagem explicando qual foi
    O throw encerra o metodo na hora (como um return), entao o repository.adicionar nao e executado e nada e guardado
    O "throws" na assinatura avisa a quem chamar que este metodo pode lancar essa excecao (checked)
    */
    public void adicionar(ServicoPrestado servicoPrestado) throws RegraNegocioException {

        // Regra 1: data no passado. LocalDate e um objeto, entao a comparacao e feita com o metodo isBefore
        // Se a data for hoje, isBefore(hoje) da false e o servico e aceito
        if (servicoPrestado.getData().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data do serviço prestado não pode estar no passado.");
        }
        //Regra 2: valor negativo. Aceita serviço gratuito/cortesia
        if (servicoPrestado.getValorCobrado() < 0) {
            throw new RegraNegocioException("O valor cobrado não pode ser negativo.");
        }
        //Passou pelas duas regras: guarda no repository
        repository.adicionar(servicoPrestado);
    }
}
