package br.edu.ifmg.poo04.visao.cmd;

import br.edu.ifmg.poo04.model.Especie;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Scanner;

/*
Classe utilitaria da visao em linha de comando: reune as leituras do teclado com validacao
usadas por mais de uma tela, para nao repetir o mesmo codigo em cada uma (DRY)
Fica no pacote visao.cmd porque le do teclado e escreve na tela, responsabilidade da camada de visao
Todos os metodos sao static: a classe nao guarda nenhum estado, entao nao precisa ser instanciada (igual a classe Math)
*/
public class Utilitarios {
    /*
    Expressao regular do formato de telefone exigido: (dd) ddddd-dddd
    static final: constante de classe, o valor nunca muda e existe uma unica copia
    */
    private static final String FORMATO_TELEFONE = "\\([0-9]{2}\\) [0-9]{5}-[0-9]{4}";
    //Formato de data brasileiro exigido no enunciado: dd/MM/yyyy
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /*
    Le o telefone do teclado ate o usuario digitar no formato (dd) ddddd-dddd
    Recebe o Scanner da tela que chamou, para nao criar outro Scanner disputando a leitura do teclado
    Recebe a mensagem para ser reaproveitado no cadastro e na alteracao do cliente
    */
    public static String lerTelefone(Scanner teclado, String mensagem) {
        String telefone; //Declarado fora do do-while para poder ser usado no while e no return
        do {
            System.out.println(mensagem + " (formato (99) 99999-9999)");
            telefone = teclado.nextLine();
            if (!telefone.matches(FORMATO_TELEFONE)) { //Se NAO casar com o formato, avisa o usuario
                System.out.println("Formato inválido! Tente novamente.");
            }
        } while (!telefone.matches(FORMATO_TELEFONE)); //Repete enquanto NAO casar com o formato

        return telefone;
    }

    /*
    Le uma data do teclado ate o usuario digitar uma data valida no formato dd/MM/yyyy
    Recebe o Scanner da tela que chamou e a mensagem, para ser reaproveitado em qualquer data (nascimento, servico, periodo)
    */
    public static LocalDate lerData(Scanner teclado, String mensagem) {
        LocalDate data = null; //Comeca null: significa "ainda nao foi lida uma data valida"
        do {
            System.out.println(mensagem + " (formato dd/MM/aaaa)");
            String texto = teclado.nextLine();
            try {
                data = LocalDate.parse(texto, FORMATO_DATA); //Se o texto for invalido, lanca a excecao e a atribuicao nao acontece
            } catch (DateTimeParseException e) { //Trata a excecao de conversao exigida no enunciado
                System.out.println("Data inválida! Tente novamente.");
            }
        } while (data == null); //Repete enquanto nenhuma data valida foi convertida

        return data; //Devolve ja como LocalDate, pronto para enviar ao controller
    }

    /*
    Converte uma data para texto no formato brasileiro dd/MM/yyyy, para exibir na tela
    (o toString do LocalDate mostra no formato internacional yyyy-MM-dd)
    */
    public static String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    /*
    Le um numero inteiro do teclado ate o usuario digitar um inteiro valido (usado nos menus e nos ids)
    Substitui o nextInt, que lanca InputMismatchException e derruba o programa se o usuario digitar uma letra
    Le a linha inteira com nextLine, entao tambem nao deixa o Enter para tras (nao precisa do nextLine extra)
    */
    public static int lerInteiro(Scanner teclado, String mensagem) {
        int numero = 0;         //Declarado fora do do-while para poder ser usado no return
        boolean valido = false; //Indica se ja foi digitado um inteiro valido (mesmo motivo do lerDouble: qualquer numero pode ser digitado)
        do {
            System.out.println(mensagem);
            String texto = teclado.nextLine().trim(); //trim remove espacos antes e depois, ex.: " 3 " vira "3"
            try {
                numero = Integer.parseInt(texto); //Se o texto nao for um inteiro, lanca a excecao e a linha de baixo nao executa
                valido = true;                    //So chega aqui se a conversao deu certo
            } catch (NumberFormatException e) { //Excecao lancada pelo parseInt quando o texto nao e um inteiro
                System.out.println("Digite apenas números inteiros! Tente novamente.");
            }
        } while (!valido); //Repete enquanto nenhum inteiro valido foi digitado

        return numero;
    }

    /*
    Le um valor decimal do teclado ate o usuario digitar um numero valido
    Aceita tanto virgula quanto ponto (50,00 ou 50.00), trocando a virgula por ponto antes de converter
    Usa nextLine + Double.parseDouble em vez de nextDouble, pois o nextDouble depende do idioma do sistema
    (em portugues so aceita virgula, em ingles so aceita ponto), ja o parseDouble sempre usa ponto
    */
    public static double lerDouble(Scanner teclado, String mensagem) {
        double valor = 0;       //Declarado fora do do-while para poder ser usado no return
        /*
        Indica se ja foi digitado um numero valido. Nao da para usar um valor sentinela
        (como o -1 do id do pet), pois qualquer numero pode ser um valor digitado
        */
        boolean valido = false;
        do {
            System.out.println(mensagem + " (exemplo: 50,00)");
            String texto = teclado.nextLine().replace(",", "."); //Troca a virgula por ponto, formato exigido pelo parseDouble
            try {
                valor = Double.parseDouble(texto); //Se o texto nao for um numero, lanca a excecao e a linha de baixo nao executa
                valido = true;                     //So chega aqui se a conversao deu certo
            } catch (NumberFormatException e) { //Excecao lancada pelo parseDouble quando o texto nao e um numero
                System.out.println("Valor inválido! Tente novamente.");
            }
        } while (!valido); //Repete enquanto nenhum numero valido foi digitado

        return valor;
    }

    /*
    Le uma espécie do teclado ate o usuario digitar uma espécie válida, conforme tem no ENUM Especie
    Recebe o Scanner da tela que chamou e a mensagem, para ser reaproveitado
    */
    public static Especie lerEspecie(Scanner teclado, String mensagem) {
        Especie especie = null; //Comeca null: significa "ainda nao foi lida uma espécie válida"
        do {
            System.out.println(mensagem + " " + Arrays.toString(Especie.values()));
            String texto = teclado.nextLine().toUpperCase().trim();
            try {
                especie = Especie.valueOf(texto); //Se o texto for invalido, lanca a excecao e a atribuicao nao acontece
            } catch (IllegalArgumentException e) { //Trata a excecao de tipo de espécie
                System.out.println("Espécie inválida! Tente novamente.");
            }
        } while (especie == null); //Repete enquanto nenhuma espécie valida foi convertida

        return especie; //Devolve ja como um ENUM Especie, pronto para enviar ao controller
    }

    /*
    Le o tipo do servico ate o usuario digitar 1 (interno) ou 2 (externo)
    Evita que uma opcao inexistente (ex.: 3) caia no else da tela e vire servico externo sem o usuario escolher
    Reaproveita o lerInteiro, que ja trata o caso de o usuario digitar letras
    Usa && no while: so repete quando o tipo e diferente de 1 E diferente de 2 (com || o laco nunca terminaria)
    */
    public static int lerTipoServico(Scanner teclado, String mensagem) {
        int tipo; //Declarado fora do do-while para poder ser usado no while e no return (escopo)
        do {
            tipo = Utilitarios.lerInteiro(teclado, mensagem); //So devolve numero inteiro valido
            if (tipo != 1 && tipo != 2) { //Numero inteiro, mas que nao corresponde a nenhum tipo
                System.out.println("Tipo inválido! Digite 1 ou 2.");
            }
        } while (tipo != 1 && tipo != 2); //Repete enquanto o tipo nao for 1 nem 2

        return tipo; //Devolve sempre 1 ou 2
    }

    /*
    Le o CRMV do responsavel por um servico interno ate o usuario digitar algo que nao esteja em branco
    O CRMV e obrigatorio: se chegasse vazio, o controller entenderia que o servico e externo
    Recebe o Scanner da tela que chamou e a mensagem, para ser reaproveitado
    */
    public static String lerResponsavel(Scanner teclado, String mensagem) {
        String responsavel = null; //Comeca null: significa "ainda nao foi lido um CRMV valido"
        do {
            System.out.println(mensagem);
            responsavel = teclado.nextLine().trim(); //trim remove espacos antes e depois
            if (responsavel.isBlank()) { //Texto vazio ou so com espacos nao e aceito
                System.out.println("Digite um CRMV válido");
                responsavel = null;
            }
        } while (responsavel == null); //Repete enquanto nenhuma responsável valido foi digitado

        return responsavel; //Devolve o responsável
    }
}
