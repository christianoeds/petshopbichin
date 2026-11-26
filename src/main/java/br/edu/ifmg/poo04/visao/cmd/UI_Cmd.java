package br.edu.ifmg.poo04.visao.cmd;

import java.util.Scanner;

/*
Menu principal do sistema em linha de comando
Nao acessa nenhum controller: apenas distribui a escolha do usuario para a tela responsavel por cada cadastro
As telas sao recebidas prontas no construtor (agregacao): elas existem sem o UI_Cmd,
mas o UI_Cmd so faz sentido se receber todas elas, pois sao as opcoes do menu
*/
public class UI_Cmd {
    //Tela do cadastro de servicos (opcao 3)
    private UiCmdServico uiCmdServico;
    //Tela do cadastro de pets (opcao 2)
    private UiCmdPet uiCmdPet;
    //Leitor do teclado para ler a opcao escolhida
    private Scanner teclado;
    //Tela do cadastro de clientes (opcao 1)
    private UiCmdCliente uiCmdCliente;
    //Tela dos servicos prestados e das consultas (opcao 4)
    private UiCmdServicoPrestado menuServicoPrestado;

    //Construtor recebe as telas por injecao de dependencia e cria o leitor do teclado
    public UI_Cmd(UiCmdCliente uiCmdCliente, UiCmdPet uiCmdPet, UiCmdServico uiCmdServico, UiCmdServicoPrestado menuServicoPrestado) {
        this.uiCmdServico = uiCmdServico;
        this.uiCmdPet = uiCmdPet;
        this.teclado = new Scanner(System.in);
        this.uiCmdCliente = uiCmdCliente;
        this.menuServicoPrestado = menuServicoPrestado;
    }

    /*
    Unico metodo publico: mostra o menu principal em laco ate o usuario escolher sair (0)
    Cada opcao chama o iniciar() de outra tela. Quando o usuario escolhe "0 - Voltar" naquela tela,
    o iniciar() dela termina e a execucao volta para ca, logo apos a chamada, e o laco mostra o menu principal de novo
    */
    public void iniciar() {
        int opcao;
        do { //do-while: o menu aparece pelo menos uma vez antes de testar a condicao
            System.out.println("=== Pet Shop ===\n" +
                    "1 - Clientes\n" +
                    "2 - Pets\n" +
                    "3 - Serviços\n" +
                    "4 - Serviços Prestados\n" +
                    "0 - Sair");
            opcao = Utilitarios.lerInteiro(teclado, "Escolha uma opção:"); //Le a opcao com validacao: digitar letra nao derruba o programa

            switch (opcao) { //Chama o iniciar() da tela correspondente a opcao escolhida
                case 1:
                    uiCmdCliente.iniciar();
                    break;
                case 2:
                    uiCmdPet.iniciar();
                    break;
                case 3:
                    uiCmdServico.iniciar();
                    break;
                case 4:
                    menuServicoPrestado.iniciar();
                    break;
                case 0: //Sai do laco e encerra o sistema, pois o main termina logo depois
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }
}
