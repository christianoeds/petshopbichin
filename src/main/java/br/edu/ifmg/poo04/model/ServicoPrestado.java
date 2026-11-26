package br.edu.ifmg.poo04.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class ServicoPrestado {
    private int id;
    private Servico servico;
    private LocalDate data;
    private double valorCobrado;
    private Pet pet;

    //Construtor padrão sem parâmetros
    public ServicoPrestado() {
    }

    //Construtor que recebe todos os atributos como parâmetros
    public ServicoPrestado(int id, Pet pet, Servico servico, double valorCobrado, LocalDate data) {
        this.id = id;
        this.servico = servico;
        this.data = data;
        this.valorCobrado = valorCobrado;
        this.pet = pet;
    }

    //Retorna o id do serviço prestado
    public int getId() {
        return id;
    }

    //Define o id do serviço prestado
    public void setId(int id) {
        this.id = id;
    }

    //Retorna o serviço (do cadastro de serviços) que foi realizado
    public Servico getServico() {
        return servico;
    }

    //Define o serviço (do cadastro de serviços) que foi realizado
    public void setServico(Servico servico) {
        this.servico = servico;
    }

    //Retorna a data do serviço prestado
    public LocalDate getData() {
        return data;
    }

    //Define a data do serviço prestado
    public void setData(LocalDate data) {
        this.data = data;
    }

    //Retorna o valor cobrado pelo serviço prestado
    public double getValorCobrado() {
        return valorCobrado;
    }

    //Define o valor cobrado pelo serviço prestado
    public void setValorCobrado(double valorCobrado) {
        this.valorCobrado = valorCobrado;
    }

    //Retorna o pet que recebeu o serviço prestado
    public Pet getPet() {
        return pet;
    }

    //Define o pet que recebeu o serviço prestado
    public void setPet(Pet pet) {
        this.pet = pet;
    }

    //Retorna a quantidade de dias desde que o serviço foi executado
    public int getDiasDaExecucaoDoServico() {
        if (this.data == null) {
            return -1;
        }
        return (int)ChronoUnit.DAYS.between(this.data, LocalDate.now());
    }

    //Faz a comparação de igualdade entre dois objetos ServicoPrestado
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ServicoPrestado that = (ServicoPrestado) o;
        return id == that.id;
    }

    //Retorna o hashcode do serviço prestado
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    //Retorna uma representação em String do serviço prestado
    @Override
    public String toString() {
        return "ServicoPrestado{" +
                "id=" + id +
                ", servico=" + servico +
                ", data=" + data +
                ", valorCobrado=" + valorCobrado +
                ", pet=" + pet +
                '}';
    }
}
