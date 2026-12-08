package br.edu.ifmg.poo04.repository.mysql;

import br.edu.ifmg.poo04.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
Classe responsavel pela conexao com o MySQL, usando o padrao de projeto SINGLETON:
o sistema inteiro usa UMA unica conexao, criada na primeira vez que alguem pede e reaproveitada nas proximas.
Abrir uma conexao com o banco e uma operacao demorada, por isso nao faz sentido abrir uma nova a cada consulta

Como o singleton e garantido:
- o atributo conexao e static: pertence a classe, e nao a um objeto, entao existe uma so para o sistema todo
- o construtor e private: ninguem consegue fazer new Conexao() fora daqui
- o unico jeito de obter a conexao e pelo metodo static getConexao()
*/
public class Conexao {

    //A conexao unica do sistema. Comeca null e so e criada no primeiro getConexao()
    private static Connection conexao;

    //Construtor privado: impede que outras classes criem objetos Conexao (parte do padrao singleton)
    private Conexao() {
    }

    /*
    Devolve a conexao com o banco, criando-a somente se ainda nao existir (null) ou se tiver sido fechada (isClosed)
    Se nao conseguir conectar, lanca uma PersistenciaException com uma mensagem amigavel
    */
    public static Connection getConexao() {
        //O try de fora existe porque o proprio isClosed() pode lancar SQLException
        try {
            if (conexao == null || conexao.isClosed()) {
                //Dados de acesso ao banco: CONFIGURACAO DA MAQUINA ONDE O SISTEMA RODA
                //Em outro computador, ajuste o usuario e a senha do MySQL instalado nele
                String url = "jdbc:mysql://localhost:3306/petshop"; //servidor:porta/nome do banco
                String usuario = "root";
                String senha = "";

                conexao = DriverManager.getConnection(url, usuario, senha); //Abre a conexao (o driver vem do pom.xml)
                System.out.println("Conectado ao MySQL!");
            }
        } catch (SQLException e) {
            //MySQL desligado, banco petshop inexistente, usuario ou senha errados...
            throw new PersistenciaException("Erro ao conectar ao banco de dados.", e);
        }
        return conexao;
    }
}
