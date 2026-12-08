package br.com.automacao.excel;

import org.apache.poi.ss.usermodel.*;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class TratadorRelatorioExcel {

    public void tratar(Path arquivo) throws IOException {
        try (InputStream entrada = new BufferedInputStream(Files.newInputStream(arquivo));
                Workbook excel = WorkbookFactory.create(entrada)) {
            Sheet aba = excel.getSheetAt(0);
            var linha = aba.getRow(2);

            DataFormatter leitor = new DataFormatter();

            int colunaUnidade = -1;
            int colunaCelula = -1;

            for (Cell celula : linha) {
                String texto = leitor.formatCellValue(celula);

                if (texto.equals("Unidade construtiva")){
                    colunaUnidade = celula.getColumnIndex();
                }
                if (texto.equals("Célula construtiva")) {
                    colunaCelula = celula.getColumnIndex();
                }
            }

            for (Row linhaDados : aba) {
                if (linhaDados.getRowNum() <= linha.getRowNum()) {
                    continue;
                }

                String valorCelula = leitor.formatCellValue(linhaDados.getCell(colunaCelula));

                if (valorCelula.contains("CURY INSTALL")) {
                    linhaDados.getCell(colunaUnidade).setCellValue("60 - Install");
                }
            }
            Path tratado = Path.of("local/tratados", "tratado-" + arquivo.getFileName());
            excel.write(Files.newOutputStream(tratado));
        }
    }
}
