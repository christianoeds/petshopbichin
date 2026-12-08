package br.edu.ifmg.poo04.service;

import br.edu.ifmg.poo04.exception.RegraNegocioException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.Repository;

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
    private Repository<ServicoPrestado> repository;

    /*
    Construtor recebe o repository por injecao de dependencia
    O parametro e do tipo da interface Repository<ServicoPrestado>, entao aceita qualquer implementacao
    (ArrayList ou MySQL). Quem escolhe qual sera usada e o Main: o service nao sabe e nao precisa saber
    onde os dados estao guardados. Por isso o repository nao e criado aqui com new
    */
    public ServicoPrestadoService(Repository<ServicoPrestado> repository) {
        this.repository = repository;
    }

    /*
    ========================================
    METODOS DE REPASSE
    ========================================
    Nao possuem regra de negocio: apenas chamam o metodo do repository e devolvem o resultado com o mesmo tipo
    */

    //Lista os servicos prestados chamando o metodo listar do repository
    public ArrayList<ServicoPrestado> listar() {
        return repository.listar();
    }

    //Busca um servico prestado pelo id chamando o metodo buscarPorId do repository (null se nao encontrar)
    public ServicoPrestado buscarPorId(int id) {
        return repository.buscarPorId(id);
    }

    //Remove um servico prestado chamando o metodo remover do repository (true se encontrou e removeu)
    public boolean remover(int id) {
        return repository.remover(id);
    }

    /*
    ========================================
    METODOS DE CONSULTA
    ========================================
    Ate a versao 2 esses filtros ficavam no ServicoPrestadoRepository. Na versao 3 eles vieram para o service,
    porque o service passa a conhecer o repository pela interface Repository, que so oferece os 5 metodos do contrato
    (adicionar, buscarPorId, listar, alterar e remover).
    Todos os filtros pegam a lista completa com repository.listar() e selecionam o que interessa aqui no service.
    Assim cada filtro e escrito uma unica vez e funciona com qualquer armazenamento (ArrayList ou MySQL)
    */

    //Busca os servicos prestados cuja data esta dentro do periodo informado (as duas pontas entram no periodo)
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<>(); //Inicia um ArrayList de resultado vazio

        for (ServicoPrestado sp : repository.listar()) { //Percorre todos os servicos prestados que o repository devolve
            LocalDate data = sp.getData(); //Pega a data do servico prestado

            // Ignora registros sem data e mantem so os que nao estao fora do periodo
            if (data != null && !data.isBefore(dataInicio) && !data.isAfter(dataFim)) {
                resultado.add(sp); //Esta dentro do periodo: adiciona no resultado
            }
        }
        return resultado; //Retorna o resultado. Se nao encontrar nenhum, o ArrayList e retornado vazio
    }

    /*
    Busca os servicos prestados de um cliente
    A comparacao usa o equals do Cliente, que compara pelo id. Por isso funciona mesmo quando os objetos
    sao diferentes (no MySQL, cada listar() cria objetos novos a partir do banco)
    */
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<>(); //Inicia um ArrayList de resultado vazio

        for (ServicoPrestado sp : repository.listar()) { //Percorre todos os servicos prestados que o repository devolve
            if (sp.getPet().getCliente().equals(cliente)) { //Pega o pet do servico prestado, depois o dono desse pet, e compara com o cliente recebido
                resultado.add(sp); //E do cliente procurado: adiciona no resultado
            }
        }
        return resultado; //Retorna o resultado. Se o cliente nao tiver servicos prestados, o ArrayList e retornado vazio
    }

    //Retorna o maior valor cobrado de um cliente, reaproveitando o buscarPorCliente deste proprio service
    public double maiorValorPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> servicosDoCliente = buscarPorCliente(cliente); //Reaproveita o metodo que ja filtra os servicos prestados do cliente
        double maior = 0; //Comeca com zero: se o cliente nao tiver servicos prestados, o metodo devolve 0

        for (ServicoPrestado sp : servicosDoCliente) { //Percorre apenas os servicos prestados desse cliente
            if (sp.getValorCobrado() > maior) { //Se o valor cobrado for maior que o maior encontrado ate agora
                maior = sp.getValorCobrado(); //Atualiza o maior valor
            }
        }
        return maior; //Retorna o maior valor. Se o cliente nao tiver servicos, retorna 0
    }

    /*
    Busca os pets que receberam servicos, pelo nome (ou parte do nome) do dono, ignorando maiusculas/minusculas
    O contains do ArrayList usa o equals do Pet (compara pelo id), por isso o mesmo pet nao aparece repetido
    */
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        ArrayList<Pet> resultado = new ArrayList<>(); //Inicia um ArrayList de pets vazio
        String nomeBuscado = nomeDono.toLowerCase(); //Converte para minusculas para a busca ignorar maiusculas/minusculas

        for (ServicoPrestado sp : repository.listar()) { //Percorre todos os servicos prestados que o repository devolve
            Pet pet = sp.getPet(); //Pega o pet que recebeu o servico
            String nomeCliente = pet.getCliente().getNome().toLowerCase(); //Pega o nome do dono do pet em minusculas

            //Se o nome do dono contem o texto buscado e o pet ainda nao esta no resultado
            if (nomeCliente.contains(nomeBuscado) && !resultado.contains(pet)) {
                resultado.add(pet); //Adiciona o pet no resultado
            }
        }
        return resultado; //Retorna o resultado. Se nao encontrar nenhum, o ArrayList e retornado vazio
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
