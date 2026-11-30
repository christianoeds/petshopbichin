package br.edu.ifmg.poo04.model;

/*
Servico interno: realizado pela propria equipe do petshop, sob responsabilidade de um veterinario (CRMV)
Herda de Servico (relacionamento "e um": um ServicoInterno e um Servico), recebendo id, descricao e valor
Acrescenta apenas o que e diferente da classe mae: o atributo crmv (heranca para a diferenca)
*/
public class ServicoInterno extends Servico {
    //CRMV (Conselho Regional de Medicina Veterinaria) do veterinario responsavel pelo procedimento
    private String crmv;

    /*
    Construtor padrao (sem parametros). Mesmo sem escrever o super(), o Java o insere automaticamente na primeira linha,
    chamando o construtor sem parametros de Servico. Os dados podem ser preenchidos depois pelos setters
    */
    public ServicoInterno() {
    }

    /*
    Construtor completo: os dados comuns a todo servico (id, descricao, valor) sao repassados para a classe mae
    pelo super, que precisa ser a primeira linha do construtor. O crmv fica nesta classe, pois so existe aqui
    */
    public ServicoInterno(int id, String descricao, double valor, String crmv) {
        super(id, descricao, valor);
        this.crmv = crmv;
    }

    /*
    Implementa o metodo abstrato de Servico: o servico interno nao tem custo extra, entao o valor final e o valor-base
    Usa getValor() porque o atributo valor e private em Servico e nao pode ser acessado diretamente pela classe filha
    */
    @Override
    public double valorFinalDoServico() {
        return this.getValor();
    }

    //Retorna o CRMV do veterinario responsavel
    public String getCrmv() {
        return crmv;
    }

    //Define o CRMV do veterinario responsavel
    public void setCrmv(String crmv) {
        this.crmv = crmv;
    }

    //Reaproveita o toString da classe mae (id, descricao e valor) com super.toString() e acrescenta o crmv
    @Override
    public String toString() {
        return super.toString() + "\nServicoInterno{" +
                "crmv='" + crmv + '\'' +
                '}';
    }
}
