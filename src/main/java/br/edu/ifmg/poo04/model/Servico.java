package br.edu.ifmg.poo04.model;

import java.util.Objects;

public abstract class Servico {
    private int id;
    private String descricao;
    private double valor;

    //Construtor padrão sem parâmetros
    public Servico() {
    }

    //Construtor que recebe todos os atributos como parâmetros
    public Servico(int id, String descricao, double valor) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
    }

    //Metodo abstrato que as classes que herdarem serão obrigadas a implementar
    public abstract double valorFinalDoServico();

    //Retorna o id do serviço
    public int getId() {
        return id;
    }

    //Define o id do serviço
    public void setId(int id) {
        this.id = id;
    }

    //Retorna a descrição do serviço
    public String getDescricao() {
        return descricao;
    }

    //Define a descrição do serviço
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    //Retorna o valor do serviço
    public double getValor() {
        return valor;
    }

    //Define o valor do serviço
    public void setValor(double valor) {
        this.valor = valor;
    }

    //Faz a comparação de igualdade entre dois objetos Servico
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Servico servico = (Servico) o;
        return id == servico.id;
    }

    //Retorna o hashcode do serviço
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    //Retorna uma representação em String do serviço
    @Override
    public String toString() {
        return "Servico{" +
                "id=" + id +
                ", descricao='" + descricao + '\'' +
                ", valor=" + valor +
                '}';
    }
}
