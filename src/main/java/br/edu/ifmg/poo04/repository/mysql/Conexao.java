package br.edu.ifmg.poo04.repository.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static Connection conexao;
    private Conexao() {
    }
    public static Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                try {
                    String url = "jdbc:mysql://localhost:3306/petshop";
                    String usuario = "root";
                    String senha = "";
                    conexao = DriverManager.getConnection(
                            url,
                            usuario,
                            senha
                    );
                    System.out.println("Conectado ao MySQL!");
                } catch (SQLException e) {
                    throw new RuntimeException(
                            "Erro ao conectar ao banco de dados.",
                            e
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conexao;
    }
}
