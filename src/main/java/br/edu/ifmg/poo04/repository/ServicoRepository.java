package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoExterno;
import br.edu.ifmg.poo04.model.ServicoInterno;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/*
Repository de servicos: guarda os servicos oferecidos pelo petshop em um ArrayList
A lista e do tipo da classe mae (Servico), por isso guarda servicos internos e externos misturados
*/
public class ServicoRepository implements Repository<Servico>{
    //Lista de servicos declarada pela classe abstrata Servico: aceita qualquer classe filha (ServicoInterno ou ServicoExterno)
    private ArrayList<Servico> servicos;

    //Construtor da classe ServicoRepository inicia a lista de servicos
    public ServicoRepository() {
        this.servicos = new ArrayList<>();
    }

    //Busca um servico pelo seu id
    public Servico buscarPorId(int id) {
        for(Servico servico : servicos) { //Percorre a lista de servico com um foreach
            if(servico.getId() == id) { // se o id do servico for igual ao id passado como parametro
                return servico; //retorna o servico encontrado
            }
        }
        return null; //Retorna null caso o servico não seja encontrado
    }

    //Lista os servicos cadastrados (internos e externos)
    public ArrayList<Servico> listar() {
        return this.servicos;
    }

    @Override
    public boolean alterar(int id, Servico servico) {
        for (int i = 0; i < servicos.size(); i++) { //Percorre a lista do indice 0 ate o ultimo
            if (servicos.get(i).getId() == id) { //Se o servico dessa posicao tem o id procurado
                servicos.set(i, servico); //Coloca o novo servico no lugar do antigo, na mesma posicao
                return true; //Retorna true: encontrou e alterou
            }
        }
        return false; //Percorreu a lista toda e nao encontrou o id: nada foi alterado
    }

    /*
    Adiciona um servico na lista. O parametro e do tipo Servico, mas recebe um ServicoInterno ou um ServicoExterno:
    como toda classe filha "e um" Servico, ela pode ser usada no lugar da mae (heranca para substituicao de tipo)
    */
    public void adicionar(Servico servico) {
        this.servicos.add(servico);
    }

    //Remove um servico da lista pelo id
    public boolean remover(int id) {
        Servico servico = buscarPorId(id); //Reaproveito o metodo busca por id já implementado
        if(servico != null) { //Se o servico é diferente de null, ou seja, se o servico for encontrado
            servicos.remove(servico);
            return true; //Retorna true se o servico for removido com sucesso
        }
        return false; //Retorna falso caso o servico não seja encontrado
    }

    /*
    Carrega os serviços a partir de um arquivo texto no formato: id;descricao;valor;tipo;crmvOuValorTerceirizado
    - tipo: "interno" ou "externo", define qual classe filha sera criada (Servico e abstrata e nao pode ser instanciada)
    - a ultima coluna muda de significado conforme o tipo: no interno e o CRMV (texto),
      no externo e o valor do profissional terceirizado (numero)
    Linhas com tipo diferente de "interno" ou "externo" sao ignoradas, para nao criar um servico com dados errados
    Se o arquivo não existir, a exceção é repassada para quem chamou o metodo decidir como avisar o usuário
    */
    public void carregarDados(String arquivo) throws FileNotFoundException {
        Scanner leitor = new Scanner(new File(arquivo)); //Abre o arquivo para leitura, igual ao Scanner do teclado

        leitor.nextLine(); //Lê a primeira linha (cabeçalho) e descarta

        while(leitor.hasNextLine()) { //Enquanto o arquivo tiver linhas para ler
            String linha     = leitor.nextLine(); //Lê a linha, ex.: 1;Banho;50.00;interno;1234 ou 7;Acupuntura;40.00;externo;80.00
            String[] partes  = linha.split(";"); //Separa as colunas pelo ;

            //Colunas comuns a todo servico, lidas do mesmo jeito para qualquer tipo
            int id           = Integer.parseInt(partes[0]); //Converte o id de texto para int
            String descricao = partes[1]; //Descrição do serviço
            double valor     = Double.parseDouble(partes[2]); //Valor-base do serviço convertido para double

            //O tipo e lido antes da ultima coluna, pois e ele que define se partes[4] e o CRMV ou o valor terceirizado
            String tipo      = partes[3];
            if (tipo.equalsIgnoreCase("interno")) { //Servico interno: a ultima coluna e o CRMV, usado como texto
                String crmv = partes[4];
                adicionar(new ServicoInterno(id, descricao, valor, crmv)); //Cria o servico interno e adiciona na lista
            } else if (tipo.equalsIgnoreCase("externo")) { //Servico externo: a ultima coluna e o valor terceirizado, convertido para double
                double valorExterno = Double.parseDouble(partes[4]);
                //Ordem dos double: primeiro o valor-base, depois o terceirizado (o compilador nao avisaria se trocasse)
                adicionar(new ServicoExterno(id, descricao, valor, valorExterno)); //Cria o servico externo e adiciona na lista
            }
            //Se o tipo nao for nenhum dos dois (ex.: erro de digitacao no arquivo), a linha e ignorada
        }

        leitor.close(); //Fecha o arquivo
    }
}
