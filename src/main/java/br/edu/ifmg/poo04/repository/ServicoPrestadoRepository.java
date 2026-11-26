package br.edu.ifmg.poo04.repository;

import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class ServicoPrestadoRepository {
    //Define o atributo servicoPrestado como sendo um array list de ServicoPrestado
    private ArrayList<ServicoPrestado> servicoPrestado;

    //Construtor padrão sem parâmetros de entrada
    public ServicoPrestadoRepository() {
        this.servicoPrestado = new ArrayList<>();
    }

    //Lista todos os serviços prestados
    public ArrayList<ServicoPrestado> listar() {
        return this.servicoPrestado;
    }

    //Carrega os dados dos serviços prestados a partir de um arquivo
    public void carregarDados(String arquivo, PetRepository petRepository, ServicoRepository servicoRepository) throws FileNotFoundException {
        Scanner leitor = new Scanner(new File(arquivo)); //Abre o arquivo para leitura, igual ao Scanner do teclado
        leitor.nextLine(); //Lê a primeira linha (cabeçalho) e descarta

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy"); //Define o formato das datas

        while(leitor.hasNextLine()) { //Enquanto o arquivo tiver linhas para ler
            String linha      = leitor.nextLine(); //Lê a linha do tipo id;idPet;idServico;valorCobrado;data
            String[] partes   = linha.split(";"); //Separa as colunas pelo ;

            int id                = Integer.parseInt(partes[0]); //Converte o id de texto para int
            int idPet             = Integer.parseInt(partes[1]); //Converte o idPet de texto para int
            int idServico         = Integer.parseInt(partes[2]); //Converte o idServico de texto para int
            double valorCobrado   = Double.parseDouble(partes[3]); //Converte o valorCobrado para double
            LocalDate data        = LocalDate.parse(partes[4], formato); //Data do serviço em LocalDate
            Pet pet               = petRepository.buscarPorId(idPet); // consulta o pet através do petRepository
            Servico servico       = servicoRepository.buscarPorId(idServico); // consulta o servico através do servicoRepository

            /*
            Se o pet e o serviço existem vai criar o Serviço Prestado, senão vai pular a linha.
            Por isso, no Main, os pets e os serviços são carregados antes dos serviços prestados
            */
            if (pet != null && servico != null) {
                adicionar(new ServicoPrestado(id, pet, servico, valorCobrado, data)); //Cria o Serviço Prestado e adiciona na lista
            }
        }
        leitor.close(); //Fecha o arquivo
    }

    // Busca os serviços prestados cuja data está dentro do período informado
    public ArrayList<ServicoPrestado> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<>();

        for (ServicoPrestado sp : this.servicoPrestado) {
            LocalDate data = sp.getData();

            // Ignora registros sem data e mantém só os que não estão fora do período
            if (data != null && !data.isBefore(dataInicio) && !data.isAfter(dataFim)) {
                resultado.add(sp);
            }
        }

        return resultado;
    }

    //Remove um serviço prestado pelo seu id
    public boolean remover(int id) {
        ServicoPrestado sp = buscarPorId(id);
        if (sp != null) {
            this.servicoPrestado.remove(sp);
            return true;
        }
        return false;
    }

    //Busca os pets que receberam serviços, pelo nome do dono
    public ArrayList<Pet> buscarBichosPorNomeDono(String nomeDono) {
        ArrayList<Pet> resultado = new ArrayList<>(); //Inicia um ArrayList de pets vazio
        String nomeBuscado = nomeDono.toLowerCase(); //Converte para minúsculas para a busca ignorar maiúsculas/minúsculas

        for(ServicoPrestado sp : servicoPrestado) { //Percorre a lista de serviço prestado com um foreach
            Pet pet = sp.getPet(); //Pega o pet que recebeu o serviço
            String nomeCliente = pet.getCliente().getNome().toLowerCase(); //Pega o nome do dono do pet em minúsculas

            //Se o nome do dono contém o texto buscado e o pet ainda não está no resultado
            if(nomeCliente.contains(nomeBuscado) && !resultado.contains(pet)) {
                resultado.add(pet); //Adiciona o pet no ArrayList
            }
        }
        return resultado; //Retorna o resultado. Se não encontrar nenhum o ArrayList é retornado vazio.
    }

    //Busca um serviço prestado pelo seu id
    public ServicoPrestado buscarPorId(int id) {
        for(ServicoPrestado sp : servicoPrestado) { //Percorre a lista de serviço prestado com um foreach
            if(sp.getId() == id) { // se o id do serviço prestado for igual ao id passado como parâmetro
                return sp; //retorna o serviço prestado encontrado
            }
        }
        return null; //Retorna null caso o serviço prestado não seja encontrado
    }

    //Busca todos os serviços prestados por cliente
    public ArrayList<ServicoPrestado> buscarPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> resultado = new ArrayList<>(); //Inicia um ArrayList de resultado vazio

        for(ServicoPrestado sp : servicoPrestado) { //Percorre a lista de serviço prestado com um foreach
            if(sp.getPet().getCliente().equals(cliente)) { // pego o pet do serviço prestado e depois o cliente dono desse pet e comparo com o cliente enviado como parâmetro
                resultado.add(sp); // adiciona no ArrayList
            }
        }
        return resultado; //Retorna o resultado. Se não encontrar nenhum o ArrayList é retornado vazio.
    }

    //Busca o maior valor de um serviço prestado por cliente
    public double maiorValorPorCliente(Cliente cliente) {
        ArrayList<ServicoPrestado> servicosDoCliente = buscarPorCliente(cliente); //Reaproveita o metodo que já filtra os serviços prestados do cliente
        double maior = 0; //Começa com zero: se o cliente não tiver serviços prestados, o método devolve 0

        for(ServicoPrestado sp : servicosDoCliente) { //Percorre apenas os serviços prestados desse cliente
            if(sp.getValorCobrado() > maior) { //Se o valor cobrado for maior que o maior encontrado até agora
                maior = sp.getValorCobrado(); //Atualiza o maior valor
            }
        }
        return maior; //Retorna o maior valor. Se o cliente não tiver serviços, retorna 0
    }

    //Adiciona um serviço prestado
    public void adicionar(ServicoPrestado servicoPrestado) {
        this.servicoPrestado.add(servicoPrestado);
    }
}
