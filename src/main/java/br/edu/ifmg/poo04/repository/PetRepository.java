package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Especie;
import br.edu.ifmg.poo04.model.Pet;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class PetRepository implements Repository<Pet>{
    //Define o atributo pets como sendo um ArrayList de objetos do tipo Pet
    private ArrayList<Pet> pets;

    // Construtor da classe PetRepository inicia a lista de pets
    public PetRepository() {
        this.pets = new ArrayList<>();
    }

    //Lista os pets cadastrados
    public ArrayList<Pet> listar() {
        return this.pets;
    }

    @Override
    public boolean alterar(int id, Pet pet) {
        for (int i = 0; i < pets.size(); i++) { //Percorre a lista do indice 0 ate o ultimo
            if (pets.get(i).getId() == id) { //Se o pet dessa posicao tem o id procurado
                pets.set(i, pet); //Coloca o novo pet no lugar do antigo, na mesma posicao
                return true; //Retorna true: encontrou e alterou
            }
        }
        return false; //Percorreu a lista toda e nao encontrou o id: nada foi alterado
    }

    //Adiciona um pet ao ArrayList de pets
    public void adicionar(Pet pet) {
        this.pets.add(pet);
    }

    //Carrega os dados dos pets a partir de um arquivo
    public void carregarDados(String arquivo, ClienteRepository clienteRepository) throws FileNotFoundException {
        Scanner leitor = new Scanner(new File(arquivo)); //Abre o arquivo para leitura, igual ao Scanner do teclado
        leitor.nextLine(); //Lê a primeira linha (cabeçalho) e descarta

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy"); //Define o formato das datas

        while(leitor.hasNextLine()) { //Enquanto o arquivo tiver linhas para ler
            String linha      = leitor.nextLine(); //Lê a linha, ex.: 1;Rex;CAO;Labrador;15/03/2019;1
            String[] partes   = linha.split(";"); //Separa as colunas pelo ;

            int id                = Integer.parseInt(partes[0]); //Converte o id de texto para int
            String nome           = partes[1]; // nome do Pet
            Especie especie       = Especie.valueOf(partes[2]); // especie do Pet
            String raca           = partes[3]; // raça do Pet
            String nascTexto      = partes[4]; // nascimento do Pet em String
            LocalDate nascimento  = LocalDate.parse(nascTexto, formato); // nascimento do Pet em LocalDate
            int idCliente         = Integer.parseInt(partes[5]); //Converte o id do cliente (chave estrangeira) para int
            Cliente dono          = clienteRepository.buscarPorId(idCliente); // consulta o cliente através do clienteRepository

            if (dono != null) { //Se o dono existe vai criar o pet, senão vai pular a linha. Por isso, no Main, os clientes são carregados antes dos pets
                adicionar(new Pet(id, nome, especie, raca, nascimento, dono)); //Cria o pet e adiciona na lista
            }
        }
        leitor.close(); //Fecha o arquivo
    }

    //Busca um pet pelo seu id
    public Pet buscarPorId(int id) {
        for(Pet pet : pets) { //Percorre a lista de pets com um foreach
            if(pet.getId() == id) { // se o id do pet for igual ao id passado como parametro
                return pet; //retorna o pet encontrado
            }
        }
        return null; //Retorna null caso o pet não seja encontrado
    }

    //Remove um pet do ArrayList de pets
    public boolean remover(int id) {
        Pet pet = buscarPorId(id); //Reaproveito o metodo busca por id já implementado
        if(pet != null) { //Se o pet é diferente de null, ou seja, se o pet for encontrado
            pets.remove(pet);
            return true; //Retorna true se o pet for removido com sucesso
        }
        return false; //Retorna falso caso o pet não seja encontrado
    }
}
