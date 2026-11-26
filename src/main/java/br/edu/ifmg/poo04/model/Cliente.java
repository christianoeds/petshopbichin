package br.edu.ifmg.poo04.model;

import java.util.Objects;

public class Cliente {
    private int id;
    private String nome;
    private String telefone;

    //Construtor padrão sem parâmetros
    public Cliente() {
    }

    //Construtor que recebe todos os atributos como parâmetros
    public Cliente(int id, String nome, String telefone) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
    }

    //Retorna o id do cliente
    public int getId() {
        return id;
    }

    //Define o id do cliente
    public void setId(int id) {
        this.id = id;
    }

    //Retorna o nome do cliente
    public String getNome() {
        return nome;
    }

    //Define o nome do cliente
    public void setNome(String nome) {
        this.nome = nome;
    }

    //Retorna o telefone do cliente
    public String getTelefone() {
        return telefone;
    }

    //Define o telefone do cliente
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    //Faz a comparação de igualdade entre dois objetos Cliente
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return id == cliente.id;
    }

    //Retorna o hashcode do cliente
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    //Retorna uma representação em String do cliente
    @Override
    public String toString() {
        return "Cliente{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", telefone='" + telefone + '\'' +
                '}';
    }
}
