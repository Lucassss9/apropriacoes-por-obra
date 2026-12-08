package br.com.automacao.sienge.relatorio;

import com.microsoft.playwright.*;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

public class RelatorioApropriacoes {
    public FrameLocator abrirRelatorio(Page aba) {
        Locator favoritos = aba.locator("button[aria-label='Favoritos']");
        Locator link = aba.locator("a[href='#/common/page/588']");
        favoritos.click();
        link.click();
        return aba.locator("iframe[title='iFramePage']").contentFrame();
    }

    public Path baixaDaObra(Page aba, BrowserContext contexto, FrameLocator relatorio, String codigoObra) {
        String nomeArquivo = "apropriacoes_" + codigoObra + ".xlsx";

        Locator obraInput = relatorio.locator("#cdEmpreendView");
        Locator undConst = relatorio.locator("[id='unidConstObraPK.cdUnidConstObra']");
        Locator documento = relatorio.locator("[id='documentoPK.cdDocumento']");
        Locator departamento = relatorio.locator("img[onclick*='consDepartamentoMult']");
        Locator nmDepartamento = relatorio.locator("[id='nmDepartamento']");
        Locator dataInicio = relatorio.locator("[id='analise.periodoInicio']");
        Locator dataFim = relatorio.locator("[id='analise.periodoFim']");
        Locator consDocPrev = relatorio.locator("[id='analise.consDocPrev']");
        Locator impTitVlApropZerados = relatorio.locator("[id='analise.impTitVlApropZerados']");
        Locator imprimirDadosEmColunas = relatorio.locator("[id='analise.imprimirDadosEmColunasNaoMescladas']");
        Locator descricao = relatorio.locator("#nmDocumento");
        Locator visuRelatorio = relatorio.locator("#visualizarButton");

        obraInput.fill(codigoObra);
        obraInput.press("Enter");
        aba.waitForTimeout(1000);

        if (!undConst.inputValue().equals("1")) {
            undConst.fill("1");
            aba.waitForTimeout(500);
        }

        while (true) {
            documento.fill("DANF");
            documento.press("Tab");

            try {
                aba.waitForCondition(
                        () -> "DANF".equalsIgnoreCase(descricao.inputValue().trim()),
                        new Page.WaitForConditionOptions().setTimeout(3000)
                );
                break;
            } catch (TimeoutError erro) {
                documento.clear();
                documento.press("Tab");
            }
        }

        aba.waitForTimeout(500);

        if (!nmDepartamento.inputValue().equals("2 Registros selecionados")) {
            departamento.click();
            aba.waitForTimeout(500);

            aba.waitForCondition(() -> aba.frame("layerFormConsulta") != null);

            Frame consulta = aba.frame("layerFormConsulta");
            Locator departamentoObra = consulta.locator("td[reference='departamentoPK.cdDepartamento'][title='8']");
            Locator departamentoInstall = consulta.locator("td[reference='departamentoPK.cdDepartamento'][title='27']");
            Locator selecionarDepartamento = consulta.locator("#pbSelecionar");

            departamentoObra.click();
            departamentoInstall.click();
            selecionarDepartamento.click();
            aba.waitForTimeout(500);
        }
        dataInicio.fill("01/01/2000");
        dataFim.fill("31/12/2500");
        consDocPrev.setChecked(false);
        impTitVlApropZerados.setChecked(true);
        imprimirDadosEmColunas.setChecked(true);

        List<Download> baixados = new java.util.ArrayList<>();
        Consumer<Download> ouvinte = baixados::add;
        contexto.onDownload(ouvinte);
        Page janelaRelatorio = aba.waitForPopup(visuRelatorio::click);

        try {
            contexto.waitForCondition(() -> !baixados.isEmpty(),
                    new BrowserContext.WaitForConditionOptions().setTimeout(60_000));

            Download arquivo = baixados.getFirst();
            Path destino = Path.of("local", nomeArquivo);
            arquivo.saveAs(destino);

            return destino;
        } finally {
            contexto.offDownload(ouvinte);

            if (!janelaRelatorio.isClosed()) {
                janelaRelatorio.close();
            }
        }
    }
}
