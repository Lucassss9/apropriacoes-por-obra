package br.com.automacao;

import br.com.automacao.cfobras.login.CFObrasLogin;
import br.com.automacao.cfobras.relatorio.ImportacaoCFObras;
import br.com.automacao.navegador.PerfilChrome;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class MainUploadCF {
    static void main() {
        ImportacaoCFObras importacaoCFObras = new ImportacaoCFObras();
        CFObrasLogin cfObrasLogin = new CFObrasLogin();
        PerfilChrome perfilChrome = new PerfilChrome();

        String urlCF = System.getenv("CF_URL");

        try (Playwright playwright = Playwright.create();
             BrowserContext contexto = perfilChrome.abrir(playwright)) {
            Page aba = contexto.pages().getFirst();
            cfObrasLogin.entrar(aba, urlCF);
            importacaoCFObras.uploadObras(aba);
        }
    }
}
