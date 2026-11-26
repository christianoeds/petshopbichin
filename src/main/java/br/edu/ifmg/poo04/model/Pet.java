package br.edu.ifmg.poo04.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public class Pet {
    private int id;
    private String nome;
    private Especie especie;
    private String raca;
    private Cliente cliente;
    private LocalDate nascimento;

    //Construtor padrão sem parâmetros
    public Pet() {
        /* Criando a composição do relacionamento Pet - Cliente
        para garantir que um Pet não exista sem ter um cliente associado */
        this.cliente = new Cliente();
    }

    //Construtor que recebe todos os atributos como parâmetros
    public Pet(int id, String nome, Especie especie, String raca, LocalDate nascimento, Cliente cliente) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.cliente = cliente;
        this.nascimento = nascimento;
    }

    //Calcula a idade do animal baseado na data de nascimento
    public int getIdade() {
        if (this.nascimento == null) {
            return -1;
        }
        return Period.between(this.nascimento, LocalDate.now()).getYears();
    }

    //Retorna o id do pet
    public int getId() {
        return id;
    }

    //Define o id do pet
    public void setId(int id) {
        this.id = id;
    }

    //Retorna o nome do pet
    public String getNome() {
        return nome;
    }

    //Define o nome do pet
    public void setNome(String nome) {
        this.nome = nome;
    }

    //Retorna a espécie do pet
    public Especie getEspecie() {
        return especie;
    }

    //Define a espécie do pet
    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    //Retorna a raça do pet
    public String getRaca() {
        return raca;
    }

    //Define a raça do pet
    public void setRaca(String raca) {
        this.raca = raca;
    }

    //Retorna o cliente (dono) do pet
    public Cliente getCliente() {
        return cliente;
    }

    //Define o cliente (dono) do pet
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    //Retorna a data de nascimento do pet
    public LocalDate getNascimento() {
        return nascimento;
    }

    //Define a data de nascimento do pet
    public void setNascimento(LocalDate nascimento) {
        this.nascimento = nascimento;
    }


    //Faz a comparação de igualdade entre dois objetos Pet
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Pet pet = (Pet) o;
        return id == pet.id;
    }

    //Retorna o hashcode do pet
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    //Retorna uma representação em String do pet
    @Override
    public String toString() {
        return "Pet{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", especie='" + especie + '\'' +
                ", raca='" + raca + '\'' +
                ", cliente=" + cliente +
                ", nascimento=" + nascimento +
                '}';
    }
}
