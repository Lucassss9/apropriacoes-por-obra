package br.com.automacao;

import br.com.automacao.navegador.PerfilChrome;
import br.com.automacao.sienge.login.SiengeLogin;
import br.com.automacao.sienge.relatorio.RelatorioApropriacoes;
import com.microsoft.playwright.*;

import java.nio.file.Path;
import java.util.List;

public class AutomacaoApropriacoes {
    public void executar() {
        String url = System.getenv("SIENGE_URL");

        PerfilChrome perfilChrome = new PerfilChrome();
        SiengeLogin siengeLogin = new SiengeLogin();
        RelatorioApropriacoes relatorioApropriacoes = new RelatorioApropriacoes();

        try (Playwright playwright = Playwright.create(); BrowserContext contexto = perfilChrome.abrir(playwright)) {
            Page aba = contexto.pages().getFirst();
            aba.navigate(url);

            siengeLogin.entrar(aba, url);

            FrameLocator formulario = relatorioApropriacoes.abrirRelatorio(aba, contexto);

            List<Download> baixados = new java.util.ArrayList<>();
            contexto.onDownload(baixados::add);
            formulario.locator("#visualizarButton").click();
            contexto.waitForCondition(() -> !baixados.isEmpty(), new BrowserContext.WaitForConditionOptions().setTimeout(60_000));

            Download arquivo = baixados.getFirst();
            Path destino = Path.of("local", arquivo.suggestedFilename());
            arquivo.saveAs(destino);
            System.out.println(destino.toAbsolutePath());

            aba.pause();
        }
    }
}
