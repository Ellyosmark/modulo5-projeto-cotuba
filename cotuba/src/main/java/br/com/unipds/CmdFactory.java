package br.com.unipds;

import org.apache.commons.cli.*;
import org.apache.commons.cli.help.HelpFormatter;

import java.io.IOException;

public class CmdFactory {

    private static final Option OPCAO_DE_DIRETORIODOS_MD = new Option("d", "dir", true,
            "Diretório que contém os arquivos md. Default: diretório atual.");
    private static final Option OPCAO_DE_FORMATO_DO_EBOOK = new Option("f", "format", true,
            "Formato de saída do ebook. Pode ser: pdf ou epub. Default: pdf");
    private static final Option OPCAO_DE_ARQUIVO_DE_SAIDA = new Option("o", "output", true,
            "Arquivo de saída do ebook. Default: book.{formato}.");
    private static final Option OPCAO_MODO_VERBOSO = new Option("v", "verbose", false,
            "Habilita modo verboso.");

    public CommandLine build(String[] args) throws IOException {
        CommandLineParser cmdParser = new DefaultParser();
        var ajuda = HelpFormatter.builder().get();
        CommandLine cmd;

        try {
            cmd = cmdParser.parse(createOptions(), args);
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            ajuda.printHelp("cotuba", "cotuba",createOptions(), "", false);
            return null;
        }
        return cmd;
    }

    private Options createOptions() {
        var options = new Options();

        options.addOption(OPCAO_DE_DIRETORIODOS_MD);

        options.addOption(OPCAO_DE_FORMATO_DO_EBOOK);

        options.addOption(OPCAO_DE_ARQUIVO_DE_SAIDA);

        options.addOption(OPCAO_MODO_VERBOSO);
        return options;
    }
}
