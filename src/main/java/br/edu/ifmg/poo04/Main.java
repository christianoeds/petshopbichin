package br.edu.ifmg.poo04;

import br.edu.ifmg.poo04.controller.*;
import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.Repository;
import br.edu.ifmg.poo04.repository.mysql.*;
import br.edu.ifmg.poo04.service.ServicoPrestadoService;
import br.edu.ifmg.poo04.visao.cmd.*;

public class Main {

    public static void main(String[] args) {

        /*
        * Trabalho de Programação Orientada a objetos - 3ª Etapa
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
        * Obs. 3 (versão 3): os dados agora ficam no MySQL. Antes de rodar, execute o script
        * src/main/resources/sql/petshop.sql (cria o banco, as tabelas e os dados iniciais) e confira
        * o usuário e a senha do banco na classe Conexao (pacote repository.mysql).
        * Os filtros que ficavam no ServicoPrestadoRepository (por período, por cliente, maior valor e
        * bichos por dono) foram para o ServicoPrestadoService, pois a interface Repository só tem os
        * 5 métodos do contrato. Assim eles funcionam com qualquer forma de armazenamento.
        */

        /*
         * ========================================
         * 1) CRIACAO DOS REPOSITORIES
         * Camada de persistencia: guarda os dados.
         * Esses objetos serao injetados nos controllers ou services.
         *
         * Versao 3: as variaveis sao declaradas pela INTERFACE Repository<T>, e nao pela classe.
         * Assim, para trocar a forma de armazenamento, basta trocar o "new": o resto do sistema
         * (services, controllers e telas) so conhece a interface e nao percebe a mudanca.
         *
         * A ordem de criacao importa, pois alguns repositories recebem outros no construtor:
         * - clientes e servicos nao dependem de ninguem
         * - pets dependem dos clientes (para montar o dono)
         * - servicos prestados dependem dos pets e dos servicos
         * ========================================
         */
        Repository<Cliente> clienteRepository                 = new ClienteRepositoryMySql();
        Repository<Servico> servicoRepository                 = new ServicoRepositoryMySql();
        Repository<Pet> petRepository                         = new PetRepositoryMySql(clienteRepository);
        Repository<ServicoPrestado> servicoPrestadoRepository = new ServicoPrestadoRepositoryMySql(petRepository, servicoRepository);

        /*
         * Para voltar a usar ArrayList + arquivos .txt (versoes 1 e 2), bastaria trocar o bloco acima por este.
         * O carregarDados nao faz parte da interface (no MySQL os dados ja estao no banco),
         * por isso os objetos sao criados com o tipo da classe, carregados, e so depois guardados nas variaveis da interface:
         *
         * ClienteRepository clientes = new ClienteRepository();
         * ServicoRepository servicos = new ServicoRepository();
         * PetRepository pets = new PetRepository();
         * ServicoPrestadoRepository prestados = new ServicoPrestadoRepository();
         * clientes.carregarDados("src/main/resources/dados/clientes.txt");  (dentro de um try/catch de FileNotFoundException)
         * ... (mesmo para servicos, pets e prestados)
         * Repository<Cliente> clienteRepository = clientes; ... e assim por diante
         */


        /*
         * ========================================
         * 2) TESTE DA CONEXAO COM O BANCO
         * Se o MySQL estiver desligado ou o banco petshop nao existir, a Conexao lanca uma PersistenciaException.
         * E melhor descobrir isso aqui, antes de abrir o menu, e encerrar com uma mensagem clara,
         * do que o programa quebrar no meio de uma operacao do usuario.
         * ========================================
         */
        try {
            Conexao.getConexao();
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage()); //Mensagem da Conexao: "Erro ao conectar ao banco de dados."
            System.out.println("Verifique se o MySQL esta ligado e se o script src/main/resources/sql/petshop.sql foi executado.");
            return; //Encerra o main: sem banco o sistema nao tem como funcionar
        }


        /*
         * ========================================
         * 3) CRIACAO DOS SERVICES
         * Camada que irá aplicar as regras de negócio.
         * ========================================
         */
        ServicoPrestadoService servicoPrestadoService = new ServicoPrestadoService(servicoPrestadoRepository);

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
