package br.com.unipds;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

import org.apache.commons.cli.CommandLine;

public class Main {

    void main(String[] args) {
        int exitCode = executar(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    int executar(String[] args) {
        CmdFactory cmdFactory = new CmdFactory();
        CommandLine cmd;

        try {
            cmd = cmdFactory.build(args);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao Construir o CLI.", e);
        }

        if (cmd == null) return 1;

        Path diretorioDosMD;
        String formato;
        Path arquivoDeSaida;
        boolean modoVerboso = false;

        try {

            String nomeDoDiretorioDosMD = cmd.getOptionValue("dir");

            if (nomeDoDiretorioDosMD != null) {
                diretorioDosMD = Paths.get(nomeDoDiretorioDosMD);
                if (!Files.isDirectory(diretorioDosMD)) {
                    throw new IllegalArgumentException(nomeDoDiretorioDosMD + " não é um diretório.");
                }
            } else {
                diretorioDosMD = Paths.get("");
            }

            String nomeDoFormatoDoEbook = cmd.getOptionValue("format");

            if (nomeDoFormatoDoEbook != null) {
                formato = nomeDoFormatoDoEbook.toLowerCase();
            } else {
                formato = "pdf";
            }

            String nomeDoArquivoDeSaidaDoEbook = cmd.getOptionValue("output");

            arquivoDeSaida = avoidDuplicatedFiles(nomeDoArquivoDeSaidaDoEbook, formato);

            modoVerboso = cmd.hasOption("verbose");

            if ("pdf".equals(formato)) {
                PdfGenerator pdfGenerator = new PdfGenerator();
                pdfGenerator.generate(arquivoDeSaida, diretorioDosMD);
            } else if ("epub".equals(formato)) {
                EpubGenarator epubGenarator = new EpubGenarator();
                epubGenarator.generate(arquivoDeSaida, diretorioDosMD);
            } else {
                throw new IllegalArgumentException("Formato do ebook inválido: " + formato);
            }

            System.out.println("Arquivo gerado com sucesso: " + arquivoDeSaida);
            return 0;

        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            if (modoVerboso) {
                System.err.println();
                ex.printStackTrace();
            }
            return 1;
        }
    }

    private static Path avoidDuplicatedFiles(String nomeDoArquivoDeSaidaDoEbook, String formato) throws IOException {
        Path arquivoDeSaida;
        if (nomeDoArquivoDeSaidaDoEbook != null) {
            arquivoDeSaida = Paths.get(nomeDoArquivoDeSaidaDoEbook);
        } else {
            arquivoDeSaida = Paths.get("book." + formato.toLowerCase());
        }
        if (Files.isDirectory(arquivoDeSaida)) {
            // deleta arquivos do diretório recursivamente
            Files.walk(arquivoDeSaida).sorted(Comparator.reverseOrder())
                    .map(Path::toFile).forEach(File::delete);
        } else {
            Files.deleteIfExists(arquivoDeSaida);
        }
        return arquivoDeSaida;
    }

}