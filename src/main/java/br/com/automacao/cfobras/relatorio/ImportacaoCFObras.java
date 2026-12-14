package br.com.automacao.cfobras.relatorio;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ImportacaoCFObras {
    public void uploadObras (Page aba) {
        boolean apareceu;

        Path caminhoRelatorio = Path.of("local/tratados");

        Locator config = aba.locator("a.side-nav-link:has-text('Configuração')");
        Locator uploadObras = aba.locator("a.side-nav-link-ref:has-text('Upload Apropriação Obras')");
        Locator selecionarPlanilha = aba.locator("#apropriacao-upload-file");
        Locator enviarESincronizar = aba.locator("button:has-text('Enviar e sincronizar')");
        Locator nomeNoResumo = aba.locator(".detail-box:has(.detail-label:text-is('Arquivo')) .detail-value");

        try {
            config.waitFor(new Locator.WaitForOptions().setTimeout(5_000));
            apareceu = true;
        } catch (TimeoutError erro) {
            apareceu = false;
        }

        if (apareceu) {
            config.click();
            uploadObras.click();

            try (var arquivos = Files.newDirectoryStream(caminhoRelatorio, "tratado-*.xlsx")){
                for (Path arquivo : arquivos) {
                    selecionarPlanilha.setInputFiles(arquivo);
                    enviarESincronizar.click();

                    Locator textoEsperado = aba.getByText(arquivo.getFileName().toString(),
                            new Page.GetByTextOptions().setExact(true));
                    try {
                        nomeNoResumo.and(textoEsperado).waitFor(new Locator.WaitForOptions().setTimeout(150_000));
                    } catch (TimeoutError erro) {
                        throw new TimeoutError("Nome não correspondente." + erro);
                    }

                    try {
                        Files.deleteIfExists(arquivo);
                    } catch (IOException erro) {
                        throw new UncheckedIOException("Falha ao limpar os relatórios antigos", erro);
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Arquivo não importado. " + e);
            }
        }
    }
}
