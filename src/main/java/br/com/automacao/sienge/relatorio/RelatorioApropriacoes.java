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

        boolean confirmouObra = true;

        Locator obraInput = relatorio.locator("#cdEmpreendView");
        Locator undConst = relatorio.locator("[id='unidConstObraPK.cdUnidConstObra']");
        Locator descricaoUnidade = relatorio.locator("#nmUnidConstObra");
        Locator lupaUnidade = relatorio.locator("img[onclick*='cadUnidConstObra']");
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

        FrameLocator consultaUnidades = relatorio.locator("iframe#layerFormConsulta").contentFrame();
        Locator unidadeObra = consultaUnidades.locator(
                "tr:has(> td[title='1']):has(> td[title='Obra']) input[name='rowSelect']");
        Locator unidadeConstrucao = consultaUnidades.locator(
                "tr:has(> td[title='2']):has(> td:text-is('Construção')) input[name='rowSelect']");
        Locator unidadeInstall = consultaUnidades.locator(
                "tr:has(> td[title='60']):has(> td[title='Cury Install']) input[name='rowSelect']");
        Locator selecionar = consultaUnidades.locator("#pbSelecionar");

        obraInput.fill(codigoObra);
        obraInput.press("Enter");
        aba.waitForTimeout(1000);
        undConst.clear();
        undConst.press("Tab");

        if (!undConst.inputValue().equals("1") || !descricaoUnidade.inputValue().trim().equals("Obra")) {
            int tentativa = 0;
            confirmouObra = false;

            while (tentativa < 2 && !confirmouObra){
                if (!descricaoUnidade.inputValue().trim().equals("Obra")) {
                    tentativa++;
                    undConst.fill("1");
                    undConst.press("Tab");
                    try {
                        aba.waitForCondition(
                                () -> "Obra".equalsIgnoreCase(descricaoUnidade.inputValue().trim()),
                                new Page.WaitForConditionOptions().setTimeout(3000)
                        );
                    } catch (TimeoutError erro) {
                        undConst.clear();
                        undConst.press("Tab");
                    }
                } else {
                    confirmouObra = true;
                    break;
                }
            }
            if (!confirmouObra) {
                lupaUnidade.click();
                consultaUnidades.locator("#tabelaConsulta").waitFor();
                boolean temUnidadeObra = unidadeObra.count() > 0;

                if (temUnidadeObra) {
                    unidadeObra.click();
                    selecionar.click();
                } else {
                    unidadeConstrucao.click();
                    unidadeInstall.click();
                    selecionar.click();
                }
            }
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
