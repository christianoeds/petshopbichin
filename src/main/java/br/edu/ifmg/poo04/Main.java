package br.edu.ifmg.poo04;

import br.edu.ifmg.poo04.controller.*;
import br.edu.ifmg.poo04.repository.*;
import br.edu.ifmg.poo04.service.ServicoPrestadoService;
import br.edu.ifmg.poo04.visao.cmd.*;

import java.io.FileNotFoundException;

public class Main {

    public static void main(String[] args) {

        /*
        * Trabalho de Programação Orientada a objetos - 2ª Etapa
        * Nome: Christiano Eduardo Dutra e Silva
        * Matrícula: 0127565
        * Obs.: Criei uma classe auxiliar, chamada Utilitarios que não estava na descrição do trabalho.
        * Essa classe possui os métodos lerTelefone, lerData, formatarData, lerInteiro, lerDouble,
        * lerEspecie, lerTipoServico e lerResponsavel. Esses três últimos provenientes da segunda etapa do projeto.
        * No geral fiz isso para evitar ter que ficar copiando e colando códigos semelhantes dentro das
        * classes da camada de visão.
        * O lerInteiro em particular foi implementado para resolver o problema de quando um usuário
        * digitava um caractere que não fosse um inteiro no menu, o que fazia com que o código quebrasse.
        * Obs. 2: No diagrama, o adicionar do ServicoPrestadoController retorna boolean. Optei por lançar uma
        * exceção customizada (RegraNegocioException, no pacote exception) quando uma regra de negócio é violada,
        * conforme aprendemos em sala de aula, pois assim a tela consegue informar ao usuário QUAL regra falhou
        * (data no passado ou valor negativo), o que não é possível apenas com true/false.
        */


        /*
         * ========================================
         * 1) CRIACAO DOS REPOSITORIES
         * Camada de persistencia: guarda os dados.
         * Esses objetos serao injetados nos controllers ou services.
         * ========================================
         */
        ClienteRepository clienteRepository                 = new ClienteRepository();
        ServicoRepository servicoRepository                 = new ServicoRepository();
        PetRepository petRepository                         = new PetRepository();
        ServicoPrestadoRepository servicoPrestadoRepository = new ServicoPrestadoRepository();


        /*
         * ========================================
         * 2) CRIACAO DOS SERVICES
         * Camada que irá aplicar as regras de negócio.
         * ========================================
         */

        ServicoPrestadoService servicoPrestadoService = new ServicoPrestadoService(servicoPrestadoRepository);

        /*
         * ========================================
         * 3) CARREGAMENTO DOS DADOS INICIAIS
         * A ordem importa: quem depende de outro precisa ser carregado depois.
         * - clientes e servicos nao dependem de ninguem
         * - pets dependem dos clientes (dono)
         * - servicos prestados dependem dos pets e dos servicos
         * ========================================
         */
        String pasta = "src/main/resources/dados/"; //Caminho da pasta dos arquivos, para nao repetir em cada chamada

        try {
            clienteRepository.carregarDados(pasta + "clientes.txt");
            servicoRepository.carregarDados(pasta + "servicos.txt");
            petRepository.carregarDados(pasta + "pets.txt", clienteRepository);
            servicoPrestadoRepository.carregarDados(pasta + "servicos_prestados.txt", petRepository, servicoRepository);
        } catch (FileNotFoundException e) { //Os repositories repassam o erro e o Main decide o que fazer
            System.out.println("Erro ao carregar os dados iniciais: " + e.getMessage());
            System.out.println("O sistema vai iniciar sem os dados que faltaram.");
        }

        /*
         * ========================================
         * 4) CRIACAO DOS CONTROLLERS
         * ========================================
         */
        ClienteController clienteController                 = new ClienteController(clienteRepository);
        ServicoController servicoController                 = new ServicoController(servicoRepository);
        PetController petController                         = new PetController(petRepository, clienteRepository);
        ServicoPrestadoController servicoPrestadoController = new ServicoPrestadoController(servicoPrestadoService, petRepository, servicoRepository);


        /*
         * ========================================
         * 5) CRIACAO DAS TELAS (visao.cmd)
         * ========================================
         */
        UiCmdCliente uiCmdCliente                 = new UiCmdCliente(clienteController);
        UiCmdPet uiCmdPet                         = new UiCmdPet(petController, clienteController);
        UiCmdServico uiCmdServico                 = new UiCmdServico(servicoController);
        UiCmdServicoPrestado uiCmdServicoPrestado = new UiCmdServicoPrestado(servicoPrestadoController, clienteController);


        /*
         * ========================================
         * 6) MENU PRINCIPAL
         * ========================================
         */
        UI_Cmd uiCmd = new UI_Cmd(uiCmdCliente, uiCmdPet, uiCmdServico, uiCmdServicoPrestado);
        uiCmd.iniciar();
    }
}
