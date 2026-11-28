
package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.io.IOException;
import java.io.InputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.Properties;

public class Conexao {

    private static final Path ARQUIVO_CONFIG =
            Paths.get("config", "db.properties");

    public static Connection conectar() throws SQLException {

        Properties propriedades = new Properties();

        if (!Files.exists(ARQUIVO_CONFIG)) {

            throw new SQLException(
                    "Arquivo config/db.properties não encontrado. "
                    + "Copie o arquivo db.properties.example "
                    + "e configure o acesso ao MySQL."
            );
        }

        try (InputStream entrada =
                     Files.newInputStream(ARQUIVO_CONFIG)) {

            propriedades.load(entrada);

        } catch (IOException e) {

            throw new SQLException(
                    "Não foi possível carregar as configurações do banco.",
                    e
            );
        }

        String url = propriedades.getProperty(
                "db.url", ""
        ).trim();

        String usuario = propriedades.getProperty(
                "db.usuario", ""
        ).trim();

        String senha = propriedades.getProperty(
                "db.senha", ""
        );

        if (url.isEmpty() || usuario.isEmpty()) {

            throw new SQLException(
                    "Configure o endereço e o usuário do banco de dados."
            );
        }

        return DriverManager.getConnection(
                url,
                usuario,
                senha
        );
    }
}
