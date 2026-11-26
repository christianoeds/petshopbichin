package br.edu.ifmg.poo04.visao.cmd;

import br.edu.ifmg.poo04.controller.ServicoController;
import br.edu.ifmg.poo04.model.Servico;

import java.util.ArrayList;
import java.util.Scanner;

/*
Tela de servicos: interage com o usuario e chama o ServicoController
Cadastra os servicos oferecidos pelo petshop (ex.: banho, tosa), que depois sao usados nos servicos prestados
*/
public class UiCmdServico {
    //Leitor do teclado, tambem repassado aos metodos do Utilitarios
    private Scanner teclado;
    //Controller de servicos, unica forma desta tela acessar os dados
    private ServicoController controller;

    //Construtor recebe o controller por injecao de dependencia e cria o leitor do teclado
    public UiCmdServico(ServicoController controller) {
        this.controller = controller;
        this.teclado = new Scanner(System.in);
    }

    //Unico metodo publico: mostra o menu de servicos em laco ate o usuario escolher voltar (0)
    public void iniciar() {
        int opcao;
        do { //do-while: o menu aparece pelo menos uma vez antes de testar a condicao
            System.out.println("=== SERVICOS ===\n" +
                    "1 - Adicionar\n" +
                    "2 - Listar\n" +
                    "3 - Alterar\n" +
                    "4 - Buscar\n" +
                    "5 - Apagar\n" +
                    "0 - Voltar");
            opcao = Utilitarios.lerInteiro(teclado, "Escolha uma opção:"); //Le a opcao com validacao: digitar letra nao derruba o programa

            switch (opcao) { //Chama o metodo privado correspondente a opcao escolhida (mesma ordem do menu de pets)
                case 1:
                    adicionar();
                    break;
                case 2:
                    listar();
                    break;
                case 3:
                    alterar();
                    break;
                case 4:
                    buscar();
                    break;
                case 5:
                    apagar();
                    break;
                case 0: //Volta para o menu principal
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    //Metodo auxiliar criado para perguntar o servico e ser reaproveitado no buscar() e no alterar()
    private Servico perguntarServico() {
        int id = Utilitarios.lerInteiro(teclado, "Id do serviço: "); //So devolve numero inteiro valido

        Servico servico = controller.buscar(id);
        if (servico == null) { //Avisa o usuario quando o id nao existe
            System.out.println("Serviço não encontrado.");
        }
        return servico; //Retorna o servico encontrado ou null
    }

    /*
    Pergunta o id, mostra os dados atuais e altera a descricao e o valor do servico
    Os setters alteram o proprio objeto guardado no repository, pois o buscar retorna a referencia dele
    */
    private void alterar() {
        Servico servico = perguntarServico();
        if (servico != null) {
            System.out.println(formatar(servico)); //Mostra os dados atuais antes de alterar
            System.out.println("Digite a descrição do serviço (deixe em branco caso não deseje alterar): ");
            String descricao = teclado.nextLine();
            if (!descricao.isBlank()) { //So altera a descricao se o usuario digitou algo
                servico.setDescricao(descricao);
            }

            //O valor e perguntado com s/n porque o lerDouble so aceita numero valido, nao aceita linha em branco
            System.out.println("Deseja alterar o valor do serviço (s/N): ");
            String resposta = teclado.nextLine();
            if (resposta.equalsIgnoreCase("n") || resposta.isBlank()) { //N ou Enter: mantem o valor (N maiusculo indica a opcao padrao)
                System.out.println("O valor do serviço não será alterado.");
            } else if (resposta.equalsIgnoreCase("s")) { //equalsIgnoreCase aceita "s" ou "S"
                servico.setValor(Utilitarios.lerDouble(teclado, "Digite o valor do serviço")); //So devolve numero valido, aceita virgula ou ponto
            } else {
                System.out.println("Você não digitou uma resposta válida. O valor do serviço não será alterado.");
            }
            System.out.println("Serviço alterado com sucesso!");
        }
    }

    //Mostra todos os servicos cadastrados, um por linha
    private void listar() {
        ArrayList<Servico> servicos = controller.listar();

        if (servicos.isEmpty()) { //A lista nunca e null, entao basta verificar se esta vazia
            System.out.println("Nenhum serviço cadastrado.");
        } else {
            for (Servico s : servicos) { //Percorre a lista e mostra cada servico
                System.out.println(formatar(s)); //Mostra o servico em uma linha resumida, no mesmo padrao das outras telas
            }
        }
    }

    /*
    Cadastra um novo servico. O id e informado pelo usuario e so e aceito se ainda nao existir,
    evitando dois servicos com o mesmo id na lista
    */
    private void adicionar() {
        int id = Utilitarios.lerInteiro(teclado, "Digite o id do serviço (se não existir será criado um novo serviço): "); //So devolve numero inteiro valido
        Servico servico = controller.buscar(id);
        if (servico == null) { //Servico nao existe: pede os dados e cadastra com o id que o usuario informou
            System.out.println("Digite a descrição do serviço: ");
            String descricao = teclado.nextLine();
            double valor = Utilitarios.lerDouble(teclado, "Digite o valor do serviço"); //So devolve numero valido, aceita virgula ou ponto
            controller.adicionar(id, descricao, valor); //O controller cria o objeto Servico e envia ao repository
            System.out.println("Serviço adicionado com sucesso! \n");
        } else { //Id ja usado: nao cadastra para nao duplicar
            System.out.println("Já existe um serviço com esse id. Nada foi feito.");
        }

    }

    //Pergunta o id e remove o servico, informando se a remocao deu certo
    private void apagar() {
        int id = Utilitarios.lerInteiro(teclado, "Id do serviço a ser removido: "); //So devolve numero inteiro valido

        boolean resposta = controller.remover(id); //O remover retorna true se encontrou e removeu

        if (!resposta) {
            System.out.println("Serviço não encontrado.");
        } else {
            System.out.println("Serviço removido com sucesso!");
        }
    }

    //Pergunta o id e mostra os dados do servico encontrado
    private void buscar() {
        Servico servico = perguntarServico();
        if (servico != null) {
            System.out.println(formatar(servico)); //Mostra o servico em uma linha resumida, no mesmo padrao das outras telas
        }
    }

    /*
    Metodo auxiliar que monta uma linha resumida do servico para exibir na tela, usado no listar, no buscar e no alterar
    Usado no lugar do toString, que mostraria o valor como 50.0 em vez de R$ 50,00
    A formatacao fica na visao, pois decidir como os dados aparecem na tela e responsabilidade desta camada
    */
    private String formatar(Servico servico) {
        return "#" + servico.getId() +
                " | " + servico.getDescricao() +
                " | Valor: R$ " + String.format("%.2f", servico.getValor()); //%.2f mostra sempre duas casas decimais
    }
}
