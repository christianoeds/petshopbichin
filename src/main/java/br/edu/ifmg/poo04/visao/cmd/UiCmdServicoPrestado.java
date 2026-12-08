package br.edu.ifmg.poo04.visao.cmd;

import br.edu.ifmg.poo04.controller.ClienteController;
import br.edu.ifmg.poo04.controller.ServicoPrestadoController;
import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.exception.RegraNegocioException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

/*
Tela de servicos prestados: interage com o usuario e chama o ServicoPrestadoController
Alem do cadastro, oferece as consultas do enunciado: servicos por periodo, servicos de um cliente,
maior valor pago por um cliente e animais atendidos pelo nome do dono
Recebe tambem o ClienteController para buscar o cliente nas consultas por cliente
*/
public class UiCmdServicoPrestado {
    //Controller de clientes, usado para buscar o cliente pelo id nas consultas por cliente
    private ClienteController controllerCliente;
    //Controller de servicos prestados, unica forma desta tela acessar os servicos prestados
    private ServicoPrestadoController controller;
    //Leitor do teclado, tambem repassado aos metodos do Utilitarios
    private Scanner teclado;

    //Construtor recebe os controllers por injecao de dependencia e cria o leitor do teclado
    public UiCmdServicoPrestado(ServicoPrestadoController controller, ClienteController controllerCliente) {
        this.controllerCliente = controllerCliente;
        this.controller        = controller;
        this.teclado           = new Scanner(System.in);
    }

    //Unico metodo publico: mostra o menu de servicos prestados em laco ate o usuario escolher voltar (0)
    public void iniciar() {
        int opcao;
        do { //do-while: o menu aparece pelo menos uma vez antes de testar a condicao
            System.out.println("=== SERVIÇOS PRESTADOS ===\n" +
                    "1 - Adicionar\n" +
                    "2 - Listar\n" +
                    "3 - Buscar\n" +
                    "4 - Apagar\n" +
                    "5 - Serviços por período\n" +
                    "6 - Serviços de um cliente\n" +
                    "7 - Maior valor pago por um cliente\n" +
                    "8 - Animais atendidos pelo nome do dono\n" +
                    "0 - Voltar");
            opcao = Utilitarios.lerInteiro(teclado, "Escolha uma opção:"); //Le a opcao com validacao: digitar letra nao derruba o programa

            /*
            O try envolve todas as opcoes do menu: se qualquer operacao com o banco falhar
            (ex.: apagar um cliente que tem pets, MySQL desligado), o repository lanca uma PersistenciaException,
            que atravessa controller e service ate chegar aqui. A mensagem e mostrada e o menu continua,
            em vez de o programa inteiro ser encerrado com erro
            */
            try {
                switch (opcao) { //Chama o metodo privado correspondente a opcao escolhida
                    case 1:
                        adicionar();
                        break;
                    case 2:
                        listar();
                        break;
                    case 3:
                        buscar();
                        break;
                    case 4:
                        apagar();
                        break;
                    case 5:
                        servicosPorPeriodo();
                        break;
                    case 6:
                        servicosDoCliente();
                        break;
                    case 7:
                        maiorValor();
                        break;
                    case 8:
                        animaisDoDono();
                        break;
                    case 0: //Volta para o menu principal
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (PersistenciaException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /*
    Cadastra um novo servico prestado: le o id, o pet, o servico, o valor cobrado e a data
    Pet e servico sao lidos em laco ate existirem, pois o servico prestado depende dos dois (agregacao)
    */
    private void adicionar() {
        //Le o id ate o usuario digitar um id que ainda nao existe, evitando ids repetidos na lista
        int id = -1; //Valor sentinela: -1 significa "ainda nao foi digitado um id valido"
        do {
            int idDigitado = Utilitarios.lerInteiro(teclado, "Digite o id do novo serviço prestado: "); //So devolve numero inteiro valido
            if (controller.buscar(idDigitado) != null) { //Se encontrou, o id ja esta em uso
                System.out.println("Já existe um serviço prestado com esse id, tente novamente.");
            } else {
                id = idDigitado; //Id livre: guarda e encerra o laco
            }
        } while (id == -1); //Repete enquanto nenhum id livre foi informado

        //Le o id do pet ate encontrar um pet cadastrado
        Pet pet;
        do {
            int idPet = Utilitarios.lerInteiro(teclado, "Digite o id do pet atendido: "); //So devolve numero inteiro valido
            pet = controller.buscarPet(idPet);
            if (pet == null) {
                System.out.println("Pet não encontrado, tente novamente.");
            }
        } while (pet == null); //Repete enquanto o pet nao for encontrado
        System.out.println("Pet: " + pet.getNome() + " (dono: " + pet.getCliente().getNome() + ")"); //Confirma para o usuario o pet escolhido

        //Le o id do servico ate encontrar um servico cadastrado
        Servico servico;
        do {
            int idServico = Utilitarios.lerInteiro(teclado, "Digite o id do serviço realizado: "); //So devolve numero inteiro valido
            servico = controller.buscarServico(idServico);
            if (servico == null) {
                System.out.println("Serviço não encontrado, tente novamente.");
            }
        } while (servico == null); //Repete enquanto o servico nao for encontrado

        //Regra do enunciado: mostrar o servico escolhido e o valor antes de digitar o valor cobrado
        System.out.println("Serviço: " + servico.getDescricao() + " - valor de tabela: R$ " + String.format("%.2f", servico.valorFinalDoServico()));
        double valorCobrado = Utilitarios.lerDouble(teclado, "Digite o valor efetivamente cobrado"); //So devolve numero valido
        LocalDate data = Utilitarios.lerData(teclado, "Digite a data do serviço"); //So devolve data valida no formato dd/MM/yyyy

        /*
        Envia os ids ao controller, que transforma em objetos Pet e Servico e cria o ServicoPrestado
        Somos obrigados a tratar as exceções aqui ou passar pra frente. Estamos tratando com o try/catch
        - Se nenhuma regra for violada, a linha do controller termina normalmente e a mensagem de sucesso e exibida
        - Se alguma regra for violada, o Java pula direto para o catch (a mensagem de sucesso nao e executada)
        */
        try {
            controller.adicionar(id, pet.getId(), servico.getId(), valorCobrado, data);
            System.out.println("Serviço prestado adicionado com sucesso! \n");
        } catch (RegraNegocioException e) {
            //getMessage() devolve o texto informado no throw do service, dizendo ao usuario qual regra foi violada
            System.out.println("Serviço prestado não foi adicionado: " + e.getMessage() + "\n");
        }
    }

    //Mostra todos os servicos prestados cadastrados
    private void listar() {
        mostrarLista(controller.listar(), "Nenhum serviço prestado cadastrado.");
    }

    //Metodo auxiliar criado para perguntar o servico prestado e ser reaproveitado no buscar()
    private ServicoPrestado perguntarServicoPrestado() {
        int id = Utilitarios.lerInteiro(teclado, "Id do serviço prestado: "); //So devolve numero inteiro valido

        ServicoPrestado sp = controller.buscar(id);
        if (sp == null) { //Avisa o usuario quando o id nao existe
            System.out.println("Serviço prestado não encontrado.");
        }
        return sp; //Retorna o servico prestado encontrado ou null
    }

    //Pergunta o id e mostra os dados do servico prestado encontrado
    private void buscar() {
        ServicoPrestado sp = perguntarServicoPrestado();
        if (sp != null) {
            System.out.println(formatar(sp));
        }
    }

    //Pergunta o id e remove o servico prestado, informando se a remocao deu certo
    private void apagar() {
        int id = Utilitarios.lerInteiro(teclado, "Id do serviço prestado a ser removido: "); //So devolve numero inteiro valido

        boolean resposta = controller.removerServicoPrestado(id); //O removerServicoPrestado retorna true se encontrou e removeu

        if (!resposta) {
            System.out.println("Serviço prestado não encontrado.");
        } else {
            System.out.println("Serviço prestado removido com sucesso!");
        }
    }

    //Pergunta duas datas e mostra os servicos prestados dentro desse periodo (inclusive as datas informadas)
    private void servicosPorPeriodo() {
        LocalDate inicio = Utilitarios.lerData(teclado, "Digite a data inicial");
        LocalDate fim    = Utilitarios.lerData(teclado, "Digite a data final");

        if (fim.isBefore(inicio)) { //Periodo invertido nunca encontraria nada, entao avisa o usuario
            System.out.println("A data final não pode ser anterior à data inicial.");
        } else {
            mostrarLista(controller.buscarPorPeriodo(inicio, fim), "Nenhum serviço prestado nesse período.");
        }
    }

    //Metodo auxiliar criado para perguntar o cliente e ser reaproveitado no servicosDoCliente() e no maiorValor()
    private Cliente perguntarCliente() {
        int id = Utilitarios.lerInteiro(teclado, "Id do cliente: "); //So devolve numero inteiro valido

        Cliente cliente = controllerCliente.buscar(id);
        if (cliente == null) { //Avisa o usuario quando o id nao existe
            System.out.println("Cliente não encontrado.");
        }
        return cliente; //Retorna o cliente encontrado ou null
    }

    //Pergunta o cliente e mostra todos os servicos prestados aos pets dele
    private void servicosDoCliente() {
        Cliente cliente = perguntarCliente();
        if (cliente != null) {
            System.out.println("Serviços prestados para " + cliente.getNome() + ":");
            mostrarLista(controller.buscarPorCliente(cliente), "Esse cliente não possui serviços prestados.");
        }
    }

    //Pergunta o cliente e mostra o maior valor que ele pagou em um servico prestado
    private void maiorValor() {
        Cliente cliente = perguntarCliente();
        if (cliente != null) {
            double maior = controller.maiorValorPorCliente(cliente);
            if (maior == 0) { //O repository devolve 0 quando o cliente nao tem servicos prestados
                System.out.println("Esse cliente não possui serviços prestados.");
            } else {
                System.out.println("Maior valor pago por " + cliente.getNome() + ": R$ " + String.format("%.2f", maior));
            }
        }
    }

    //Pergunta o nome (ou parte do nome) do dono e mostra os animais dele que receberam servicos
    private void animaisDoDono() {
        System.out.println("Digite o nome do dono (pode ser só parte do nome): ");
        String nome = teclado.nextLine();

        ArrayList<Pet> pets = controller.buscarBichosPorNomeDono(nome);
        if (pets.isEmpty()) { //A lista nunca e null, entao basta verificar se esta vazia
            System.out.println("Nenhum animal encontrado para esse dono.");
        } else {
            for (Pet p : pets) { //Mostra cada pet com o nome do dono, pois a busca pode encontrar mais de um dono
                System.out.println("#" + p.getId() + " | " + p.getNome() + " | " + p.getEspecie() + ", " + p.getRaca() + " | Dono: " + p.getCliente().getNome());
            }
        }
    }

    /*
    Metodo auxiliar que mostra uma lista de servicos prestados, um por linha, ou a mensagem se estiver vazia
    Criado para nao repetir o mesmo for no listar(), no servicosPorPeriodo() e no servicosDoCliente()
    */
    private void mostrarLista(ArrayList<ServicoPrestado> lista, String mensagemVazia) {
        if (lista.isEmpty()) { //A lista nunca e null, entao basta verificar se esta vazia
            System.out.println(mensagemVazia);
        } else {
            for (ServicoPrestado sp : lista) {
                System.out.println(formatar(sp));
            }
        }
    }

    /*
    Metodo auxiliar que monta uma linha resumida do servico prestado para exibir na tela
    Usado no lugar do toString, que mostraria todos os dados do pet, do cliente e do servico em uma linha muito longa
    */
    private String formatar(ServicoPrestado sp) {
        return "#" + sp.getId() +
                " | " + Utilitarios.formatarData(sp.getData()) +
                " | Pet: " + sp.getPet().getNome() + " (dono: " + sp.getPet().getCliente().getNome() + ")" +
                " | Serviço: " + sp.getServico().getDescricao() +
                " | Cobrado: R$ " + String.format("%.2f", sp.getValorCobrado());
    }
}
