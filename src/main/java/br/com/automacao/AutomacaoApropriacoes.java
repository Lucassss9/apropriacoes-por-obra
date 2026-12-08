package br.com.automacao;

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
        limparRelatorios();

        String url = System.getenv("SIENGE_URL");
        String[] codigoObra = System.getenv("CODIGO_OBRAS").split(",");

        PerfilChrome perfilChrome = new PerfilChrome();
        SiengeLogin siengeLogin = new SiengeLogin();
        RelatorioApropriacoes relatorioApropriacoes = new RelatorioApropriacoes();

        try (Playwright playwright = Playwright.create(); BrowserContext contexto = perfilChrome.abrir(playwright)) {
            Page aba = contexto.pages().getFirst();
            aba.navigate(url);

            siengeLogin.entrar(aba, url);

            FrameLocator formulario = relatorioApropriacoes.abrirRelatorio(aba);

            for(String codigos : codigoObra){
                relatorioApropriacoes.baixaDaObra(aba, contexto, formulario, codigos);
            }

            aba.pause();
        }
    }

    private void limparRelatorios() {
        Path pasta = Path.of("local");

        if (Files.notExists(pasta)) {
            return;
        }

        try (var arquivos = Files.newDirectoryStream(pasta, "apropriacoes_*.xlsx")) {
            for (Path arquivo : arquivos) {
                Files.deleteIfExists(arquivo);
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Falha ao limpar os relatórios antigos", erro);
        }
    }
}
