package br.com.automacao;

import br.com.automacao.cfobras.login.CFObrasLogin;
import br.com.automacao.cfobras.relatorio.ImportacaoCFObras;
import br.com.automacao.excel.TratadorRelatorioExcel;
import br.com.automacao.navegador.PerfilChrome;
import br.com.automacao.sienge.login.SiengeLogin;
import br.com.automacao.sienge.relatorio.RelatorioApropriacoes;
import com.microsoft.playwright.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AutomacaoApropriacoes {
    public void executar() {
        limparRelatoriosTratados();

        String urlSienge = System.getenv("SIENGE_URL");
        String urlCF = System.getenv("CF_URL");
        String[] codigoObra = System.getenv("CODIGO_OBRAS").split(",");

        PerfilChrome perfilChrome = new PerfilChrome();
        SiengeLogin siengeLogin = new SiengeLogin();
        CFObrasLogin cfObrasLogin = new CFObrasLogin();
        RelatorioApropriacoes relatorioApropriacoes = new RelatorioApropriacoes();
        ImportacaoCFObras importacaoCFObras = new ImportacaoCFObras();
        TratadorRelatorioExcel tratadorRelatorioExcel = new TratadorRelatorioExcel();

        try (Playwright playwright = Playwright.create(); BrowserContext contexto = perfilChrome.abrir(playwright)) {
            Page aba = contexto.pages().getFirst();
            aba.navigate(urlSienge);

            siengeLogin.entrar(aba, urlSienge);

            FrameLocator formulario = relatorioApropriacoes.abrirRelatorio(aba);

            for(String codigos : codigoObra){
                Path destino = relatorioApropriacoes.baixaDaObra(aba, contexto, formulario, codigos);
                tratadorRelatorioExcel.tratar(destino);
                Files.deleteIfExists(destino);
            }
            cfObrasLogin.entrar(aba, urlCF);
            aba.pause();
            importacaoCFObras.uploadObras(aba);
            aba.pause();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void limparRelatoriosTratados() {
        Path pasta = Path.of("local/tratados");

        if (Files.notExists(pasta)) {
            return;
        }

        try (var arquivos = Files.newDirectoryStream(pasta, "tratado-*.xlsx")) {
            for (Path arquivo : arquivos) {
                Files.deleteIfExists(arquivo);
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Falha ao limpar os relatórios antigos", erro);
        }
    }
}