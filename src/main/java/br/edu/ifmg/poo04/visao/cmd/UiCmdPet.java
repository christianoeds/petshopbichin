package br.edu.ifmg.poo04.visao.cmd;

import br.edu.ifmg.poo04.controller.ClienteController;
import br.edu.ifmg.poo04.controller.PetController;
import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Especie;
import br.edu.ifmg.poo04.model.Pet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

/*
Tela de pets: interage com o usuario e chama o PetController
Recebe tambem o ClienteController porque o cliente so pode ser criado junto com o pet (composicao):
ao adicionar um pet, se o dono informado nao existir, ele e cadastrado nesse momento
*/
public class UiCmdPet {
    //Leitor do teclado, tambem repassado aos metodos do Utilitarios
    private Scanner teclado;
    //Controller de clientes, usado para buscar o dono e cadastrar um novo cliente junto com o pet
    private ClienteController controllerCliente;
    //Controller de pets, unica forma desta tela acessar os dados dos pets
    private PetController controller;


    //Construtor recebe os controllers por injecao de dependencia e cria o leitor do teclado
    public UiCmdPet(PetController controller, ClienteController controllerCliente) {
        this.controller = controller;
        this.controllerCliente = controllerCliente;
        this.teclado = new Scanner(System.in);
    }

    //Unico metodo publico: mostra o menu de pets em laco ate o usuario escolher voltar (0)
    public void iniciar() {
        int opcao;
        do { //do-while: o menu aparece pelo menos uma vez antes de testar a condicao
            System.out.println("=== Pets ===\n" +
                    "1 - Adicionar\n" +
                    "2 - Listar\n" +
                    "3 - Alterar\n" +
                    "4 - Buscar\n" +
                    "5 - Apagar\n" +
                    "0 - Voltar");
            opcao = Utilitarios.lerInteiro(teclado, "Escolha uma opção:"); //Le a opcao com validacao: digitar letra nao derruba o programa

            /*
            O try envolve todas as opcoes do menu: se qualquer operacao com o banco falhar
            (ex.: apagar um pet que tem servicos prestados, MySQL desligado), o repository lanca uma PersistenciaException,
            que atravessa o controller ate chegar aqui. A mensagem e mostrada e o menu continua,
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
            } catch (PersistenciaException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /*
    Cadastra um novo pet. Primeiro pergunta o dono: se o cliente nao existir, ele e criado nesse momento,
    pois um pet nao pode existir sem cliente e o cliente so e criado junto com o pet (composicao)
    */
    private void adicionar() {
        int idCliente = Utilitarios.lerInteiro(teclado, "Digite o id do cliente (se não existir será criado um novo cliente): "); //So devolve numero inteiro valido
        Cliente cliente = controllerCliente.buscar(idCliente);
        if (cliente == null) { //Cliente nao existe: pede os dados e cadastra com o id que o usuario informou
            System.out.println("Digite o nome do cliente: ");
            String nomeCliente = teclado.nextLine();
            String telefoneCliente = Utilitarios.lerTelefone(teclado, "Digite o telefone do cliente"); //So devolve telefone no formato valido
            controllerCliente.adicionar(idCliente, nomeCliente, telefoneCliente);
        }

        //Le o id do pet ate o usuario digitar um id que ainda nao existe, evitando ids repetidos na lista
        int id = -1; //-1 significa "ainda nao foi digitado um id valido"
        do {
            int idDigitado = Utilitarios.lerInteiro(teclado, "Digite o id do novo pet: "); //So devolve numero inteiro valido
            if (controller.buscar(idDigitado) != null) { //Se encontrou, o id ja esta em uso
                System.out.println("Esse pet já existe, tente novamente: ");
            } else {
                id = idDigitado; //Id livre: guarda e encerra o laco
            }
        } while (id == -1); //Repete enquanto nenhum id livre foi informado

        //Com o id garantido, le os demais dados do pet uma unica vez
        System.out.println("Digite o nome do Pet: ");
        String nome = teclado.nextLine();
        Especie especie = Utilitarios.lerEspecie(teclado, "Digite a espécie do Pet"); //Devolve uma espécie válida de acordo com o ENUM
        System.out.println("Digite a raça do Pet: ");
        String raca = teclado.nextLine();
        LocalDate nascimento = Utilitarios.lerData(teclado, "Digite a data de nascimento do Pet"); //So devolve data valida no formato dd/MM/yyyy
        controller.adicionar(id, nome, especie, raca, nascimento, idCliente); //O controller transforma o idCliente no objeto Cliente e cria o Pet
        System.out.println("Pet adicionado com sucesso! \n");
    }

    //Mostra todos os pets cadastrados, um por linha
    private void listar() {
        ArrayList<Pet> pets = controller.listar();

        if (pets.isEmpty()) { //A lista nunca e null, entao basta verificar se esta vazia
            System.out.println("Nenhum pet cadastrado.");
        } else {
            for (Pet p : pets) { //Percorre a lista e mostra cada pet
                System.out.println(formatar(p)); //Mostra o pet em uma linha resumida, com a data no formato brasileiro
            }
        }
    }

    //Metodo auxiliar criado para perguntar o pet e ser reaproveitado no buscar() e no alterar()
    private Pet perguntarPet() {
        int id = Utilitarios.lerInteiro(teclado, "Id do pet: "); //So devolve numero inteiro valido

        Pet pet = controller.buscar(id);
        if (pet == null) { //Avisa o usuario quando o id nao existe
            System.out.println("Pet não encontrado.");
        }
        return pet; //Retorna o pet encontrado ou null
    }

    /*
    Pergunta o id, mostra os dados atuais e altera os dados do pet. Campos deixados em branco nao sao alterados
    O buscar devolve um objeto montado a partir do banco (uma copia em memoria): os setters mudam so essa copia,
    por isso no final o objeto e enviado ao controller.alterar, que pede ao repository para gravar (UPDATE)
    */
    private void alterar() {
        Pet pet = perguntarPet();
        if (pet != null) {
            //Mostra os dados atuais antes de alterar
            System.out.println(formatar(pet));

            //Alterando o nome do pet
            System.out.println("Digite o nome do pet (deixe em branco caso não deseje alterar): ");
            String nome = teclado.nextLine();
            if (!nome.isBlank()) { //So altera o nome se o usuario digitou algo
                pet.setNome(nome);
            }

            //Alterando a espécie do pet
            //A espécie e perguntada com s/n porque o lerEspécie so aceita espécie valida, nao aceita linha em branco
            System.out.println("Deseja alterar a espécie? (s/N)");
            String rEspecie = teclado.nextLine();
            if (rEspecie.equalsIgnoreCase("n") || rEspecie.isBlank()) { //N ou Enter: mantem a espécie (N maiusculo indica a opcao padrao)
                System.out.println("A espécie não será alterada.");
            } else if (rEspecie.equalsIgnoreCase("s")) { //equalsIgnoreCase aceita "s" ou "S"
                pet.setEspecie(Utilitarios.lerEspecie(teclado, "Digite a espécie do pet"));
            } else {
                System.out.println("Você não digitou uma resposta válida. A espécie não será alterada.");
            }

            //Alterando a raça do Pet
            System.out.println("Digite a raça do pet (deixe em branco caso não deseje alterar): ");
            String raca = teclado.nextLine();
            if (!raca.isBlank()) { //So altera a raca se o usuario digitou algo
                pet.setRaca(raca);
            }

            //Alterando a data de nascimento do Pet
            //A data e perguntada com s/n porque o lerData so aceita data valida, nao aceita linha em branco
            System.out.println("Deseja alterar a data de nascimento? (s/N)");
            String resposta = teclado.nextLine();
            if (resposta.equalsIgnoreCase("n") || resposta.isBlank()) { //N ou Enter: mantem a data (N maiusculo indica a opcao padrao)
                System.out.println("A data de nascimento não será alterada.");
            } else if (resposta.equalsIgnoreCase("s")) { //equalsIgnoreCase aceita "s" ou "S"
                pet.setNascimento(Utilitarios.lerData(teclado, "Digite o nascimento do pet"));
            } else {
                System.out.println("Você não digitou uma resposta válida. A data não será alterada.");
            }

            //Alterando o dono do Pet
            //O id do dono e lido como texto para permitir deixar em branco (o lerInteiro nao aceita linha vazia)
            System.out.println("Digite o id do dono (deixe em branco caso não deseje alterar): ");
            String idCliente = teclado.nextLine().trim();
            if (!idCliente.isBlank()) { //So altera o dono se o usuario digitou algo
                try {
                    Cliente c = controllerCliente.buscar(Integer.parseInt(idCliente)); //Converte o texto para int e busca o cliente
                    if (c != null) { //So troca o dono se o cliente existir, para o pet nunca ficar sem dono (composicao)
                        pet.setCliente(c);
                    } else {
                        System.out.println("Você não digitou um id de cliente válido. O cliente foi mantido.");
                    }
                } catch (NumberFormatException e) { //Se digitar letras, o parseInt lanca a excecao: mantem o dono atual
                    System.out.println("O id deve ser um número inteiro. O cliente foi mantido.");
                }
            }

            //Envia o pet alterado para o controller gravar (no MySQL, e aqui que o UPDATE acontece)
            //So mostra sucesso se o repository confirmar que encontrou e alterou
            if (controller.alterar(pet)) {
                System.out.println("Pet alterado com sucesso! \n");
            } else {
                System.out.println("Não foi possível alterar o pet.");
            }
        }
    }

    //Pergunta o id e mostra os dados do pet encontrado
    private void buscar() {
        Pet pet = perguntarPet();
        if (pet != null) {
            System.out.println(formatar(pet)); //Mostra o pet em uma linha resumida, com a data no formato brasileiro
        }
    }

    //Pergunta o id e remove o pet, informando se a remocao deu certo
    private void apagar() {
        int id = Utilitarios.lerInteiro(teclado, "Id do pet a ser removido: "); //So devolve numero inteiro valido

        boolean resposta = controller.remover(id); //O remover retorna true se encontrou e removeu

        if (!resposta) {
            System.out.println("Pet não encontrado.");
        } else {
            System.out.println("Pet removido com sucesso!");
        }
    }

    /*
    Metodo auxiliar que monta uma linha resumida do pet para exibir na tela, usado no listar, no buscar e no alterar
    Usado no lugar do toString, que mostra a data no formato internacional (yyyy-MM-dd) e todos os dados do cliente
    A formatacao fica na visao, pois decidir como os dados aparecem na tela e responsabilidade desta camada
    */
    private String formatar(Pet pet) {
        return "#" + pet.getId() +
                " | " + pet.getNome() +
                " | " + pet.getEspecie() + ", " + pet.getRaca() +
                " | Nascimento: " + Utilitarios.formatarData(pet.getNascimento()) +
                " (" + pet.getIdade() + " anos)" +
                " | Dono: " + pet.getCliente().getNome() + " (id " + pet.getCliente().getId() + ")";
    }

}
