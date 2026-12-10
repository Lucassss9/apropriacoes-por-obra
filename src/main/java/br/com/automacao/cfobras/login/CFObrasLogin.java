package br.com.automacao.cfobras.login;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

public class CFObrasLogin {
    public void entrar (Page aba, String url) {
        aba.navigate(url);

        String email = System.getenv("CF_EMAIL_SP");
        String senha = System.getenv("CF_SENHA_SP");
        boolean apareceu;

        Locator inputEmail = aba.locator("[id='input-1']");
        Locator inputSenha = aba.locator("[id='password']");
        Locator botaoEntrar = aba.locator("button:has-text('Entrar')");

        try {
            inputEmail.waitFor(new Locator.WaitForOptions().setTimeout(10_000));
            apareceu = true;
        } catch (TimeoutError e) {
            apareceu = false;
        }

        if (apareceu){
            if (!inputEmail.equals(email)) {
                inputEmail.fill(email);
            }

            if (!inputSenha.equals(senha)) {
                inputSenha.fill(senha);
            }
            botaoEntrar.click();
        }

        selecionarFilial(aba);
    }

    private void selecionarFilial (Page aba) {
        String filial = System.getenv("CF_FILIAL");
        boolean apareceu;

        Locator botaoSelecionarFiliar = aba.locator("button:has-text('Selecionar Agora')");
        Locator inputFilial = aba.locator("input[aria-label='Buscar filial']");
        Locator menuFilial = aba.locator("a[role='menuitem']:has-text('CCISA188 - NOVO MUNDO CARRÃO')");

        try {
            botaoSelecionarFiliar.waitFor(new Locator.WaitForOptions().setTimeout(5_000));
            apareceu = true;
        } catch (TimeoutError erro) {
            apareceu = false;
        }

        if (apareceu) {
            botaoSelecionarFiliar.click();
            inputFilial.fill(filial);
            menuFilial.click();
        }
    }
}
