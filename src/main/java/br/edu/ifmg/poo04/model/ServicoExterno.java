package br.edu.ifmg.poo04.model;

/*
Servico externo: realizado por um profissional terceirizado (ex.: acupuntura para caes), por isso tem um custo extra
Herda de Servico (relacionamento "e um": um ServicoExterno e um Servico), recebendo id, descricao e valor
Acrescenta apenas o que e diferente da classe mae: o atributo valorTerceirizado (heranca para a diferenca)
*/
public class ServicoExterno extends Servico {
    //Valor cobrado pelo profissional terceirizado, somado ao valor-base no valor final do servico
    private double valorTerceirizado;

    /*
    Construtor padrao (sem parametros). O super() chama o construtor sem parametros de Servico
    Aqui ele esta escrito explicitamente, mas e opcional: se for omitido, o Java o insere automaticamente
    */
    public ServicoExterno() {
        super();
    }

    /*
    Construtor completo: os dados comuns a todo servico (id, descricao, valor) sao repassados para a classe mae
    pelo super, que precisa ser a primeira linha do construtor. O valorTerceirizado fica nesta classe, pois so existe aqui
    Atencao: valor e valorTerceirizado sao ambos double, entao o compilador nao avisa se a ordem for trocada na chamada
    */
    public ServicoExterno(int id, String descricao, double valor, double valorTerceirizado) {
        super(id, descricao, valor);
        this.valorTerceirizado = valorTerceirizado;
    }

    //Retorna o valor cobrado pelo profissional terceirizado
    public double getValorTerceirizado() {
        return valorTerceirizado;
    }

    //Define o valor cobrado pelo profissional terceirizado
    public void setValorTerceirizado(double valorTerceirizado) {
        this.valorTerceirizado = valorTerceirizado;
    }

    /*
    Implementa o metodo abstrato de Servico: o valor final e o valor-base mais o valor do profissional terceirizado
    O valor-base e lido pelo getValor() porque o atributo valor e private em Servico (a filha nao acessa direto),
    ja o valorTerceirizado e acessado direto porque e um atributo desta propria classe
    */
    @Override
    public double valorFinalDoServico() {
        return this.getValor() + this.valorTerceirizado;
    }

    //Reaproveita o toString da classe mae (id, descricao e valor) com super.toString() e acrescenta o valorTerceirizado
    @Override
    public String toString() {
        return super.toString() + "\nServicoExterno{" +
                "valorTerceirizado=" + valorTerceirizado +
                '}';
    }
}
