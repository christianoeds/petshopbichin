package br.edu.ifmg.poo04.visao.cmd;

import br.edu.ifmg.poo04.controller.ClienteController;
import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Cliente;

import java.util.ArrayList;
import java.util.Scanner;

/*
Tela de clientes: interage com o usuario e chama o ClienteController
Nao tem a opcao de adicionar, pois o cliente so pode ser criado junto com o pet (composicao)
*/
public class UiCmdCliente {
    //Controller de clientes, unica forma desta tela acessar os dados
    private ClienteController controller;
    //Leitor do teclado
    private Scanner teclado;

    //Construtor recebe o controller por injecao de dependencia e cria o leitor do teclado
    public UiCmdCliente(ClienteController controller) {
        this.controller = controller;
        this.teclado = new Scanner(System.in);
    }

    //Metodo auxiliar criado para perguntar o cliente e ser reaproveitado no buscar() e no alterar()
    private Cliente perguntarCliente() {
        int id = Utilitarios.lerInteiro(teclado, "Id do cliente: "); //So devolve numero inteiro valido

        Cliente cliente = controller.buscar(id);
        if (cliente == null) { //Avisa o usuario quando o id nao existe
            System.out.println("Cliente não encontrado.");
        }
        return cliente; //Retorna o cliente encontrado ou null
    }

    //Pergunta o id e mostra os dados do cliente encontrado
    private void buscar() {
        Cliente cliente = perguntarCliente();
        if (cliente != null) {
            System.out.println(formatar(cliente)); //Mostra o cliente em uma linha resumida, no mesmo padrao das outras telas
        }
    }

    //Mostra todos os clientes cadastrados, um por linha
    private void listar() {
        ArrayList<Cliente> clientes = controller.listar();

        if (clientes.isEmpty()) { //A lista nunca e null, entao basta verificar se esta vazia
            System.out.println("Nenhum cliente cadastrado.");
        } else {
            for (Cliente c : clientes) { //Percorre a lista e mostra cada cliente
                System.out.println(formatar(c)); //Mostra o cliente em uma linha resumida, no mesmo padrao das outras telas
            }
        }

    }

    //Unico metodo publico: mostra o menu de clientes em laco ate o usuario escolher voltar (0)
    public void iniciar() {
        int opcao;
        do { //do-while: o menu aparece pelo menos uma vez antes de testar a condicao
            System.out.println("=== CLIENTES ===\n" +
                    "1 - Listar\n" +
                    "2 - Buscar\n" +
                    "3 - Alterar\n" +
                    "4 - Apagar\n" +
                    "0 - Voltar");
            opcao = Utilitarios.lerInteiro(teclado, "Escolha uma opção:"); //Le a opcao com validacao: digitar letra nao derruba o programa

            /*
            O try envolve todas as opcoes do menu: se qualquer operacao com o banco falhar
            (ex.: apagar um cliente que tem pets, MySQL desligado), o repository lanca uma PersistenciaException,
            que atravessa o controller ate chegar aqui. A mensagem e mostrada e o menu continua,
            em vez de o programa inteiro ser encerrado com erro
            */
            try {
                switch (opcao) { //Chama o metodo privado correspondente a opcao escolhida
                    case 1:
                        listar();
                        break;
                    case 2:
                        buscar();
                        break;
                    case 3:
                        alterar();
                        break;
                    case 4:
                        apagar();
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
    Pergunta o id, mostra os dados atuais e altera o nome e o telefone do cliente
    O buscar devolve um objeto montado a partir do banco (uma copia em memoria): os setters mudam so essa copia,
    por isso no final o objeto e enviado ao controller.alterar, que pede ao repository para gravar (UPDATE)
    */
    private void alterar() {
        Cliente cliente = perguntarCliente();
        if (cliente != null) {
            System.out.println(formatar(cliente)); //Mostra os dados atuais antes de alterar
            System.out.println("Digite o novo nome do cliente (deixe em branco caso não deseje alterar): ");
            String nome = teclado.nextLine();
            if (!nome.isBlank()) { //So altera o nome se o usuario digitou algo
                cliente.setNome(nome);
            }

            //O telefone e perguntado com s/n porque o lerTelefone so aceita telefone valido, nao aceita linha em branco
            System.out.println("Deseja alterar o telefone do cliente? (s/N)");
            String resposta = teclado.nextLine();
            if (resposta.equalsIgnoreCase("n") || resposta.isBlank()) { //N ou Enter: mantem o telefone (N maiusculo indica a opcao padrao)
                System.out.println("O telefone não será alterado.");
            } else if (resposta.equalsIgnoreCase("s")) { //equalsIgnoreCase aceita "s" ou "S"
                cliente.setTelefone(Utilitarios.lerTelefone(teclado, "Digite o novo telefone do cliente")); //So devolve telefone no formato valido
            } else {
                System.out.println("Você não digitou uma resposta válida. O telefone não será alterado.");
            }
            //Envia o cliente alterado para o controller gravar (no MySQL, e aqui que o UPDATE acontece)
            //So mostra sucesso se o repository confirmar que encontrou e alterou
            if (controller.alterar(cliente)) {
                System.out.println("Cliente alterado com sucesso! \n");
            } else {
                System.out.println("Não foi possível alterar o cliente.");
            }
        }
    }

    //Pergunta o id e remove o cliente, informando se a remocao deu certo
    private void apagar() {
        int id = Utilitarios.lerInteiro(teclado, "Id do cliente a ser removido: "); //So devolve numero inteiro valido

        boolean resposta = controller.remover(id); //O remover retorna true se encontrou e removeu

        if (!resposta) {
            System.out.println("Cliente não encontrado.");
        } else {
            System.out.println("Cliente removido com sucesso!");
        }
    }

    /*
    Metodo auxiliar que monta uma linha resumida do cliente para exibir na tela, usado no listar, no buscar e no alterar
    Usado no lugar do toString para seguir o mesmo padrao de exibicao das outras telas
    A formatacao fica na visao, pois decidir como os dados aparecem na tela e responsabilidade desta camada
    */
    private String formatar(Cliente cliente) {
        return "#" + cliente.getId() +
                " | " + cliente.getNome() +
                " | Telefone: " + cliente.getTelefone();
    }
}
