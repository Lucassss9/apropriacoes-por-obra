package br.com.automacao.sienge.login;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class SiengeLogin {
    public void entrar (Page aba, String url) {
        aba.navigate(url);

        Locator botaoEntrar = aba.locator("#btnEntrarComSiengeID");
        Locator entrarNaConta = aba.getByTestId("sign-in-v2-current-user-login");
        botaoEntrar.click();
        entrarNaConta.click();

        Locator prosseguir = aba.locator("#formEsqueceuSenha a.Button-prim");
        Locator favoritos = aba.locator("button[aria-label='Favoritos']");
        prosseguir.or(favoritos).first().waitFor();

        if (prosseguir.isVisible()) {
            prosseguir.click();
        }
        favoritos.waitFor();
    }
}
