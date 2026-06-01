package com.example.servicos.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import com.example.servicos.model.Atividade;
import com.example.servicos.model.Usuario;

@Service
public class RelatorioPdfService {

    private static final float MARGEM = 50;
    private static final float ALTURA_LINHA = 16;
    private static final DateTimeFormatter DATA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_CURTA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter MES_FORMATTER = DateTimeFormatter.ofPattern("MMMM", Locale.forLanguageTag("pt-BR"));
    private static final DateTimeFormatter HORA_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public byte[] gerarCronograma(Usuario usuario, PeriodoFiltro periodo, List<Atividade> atividades)
            throws IOException {
        List<Atividade> atividadesOrdenadas = atividades.stream()
                .sorted(Comparator.comparing(Atividade::getData).thenComparing(Atividade::getHora))
                .toList();

        LocalDate hoje = LocalDate.now();
        LocalDate dataInicio = periodo.inicio(hoje);
        LocalDate dataFim = periodo.fim(hoje);

        try (PDDocument documento = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDFont fonteNormal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDFont fonteNegrito = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            // Gerenciador de páginas e escrita com quebra de linha (wrap) e paginação automática
            class PageWriter {
                private PDDocument doc;
                private PDPage page;
                private PDPageContentStream stream;
                private Cursor cursor;

                PageWriter(PDDocument doc) throws IOException {
                    this.doc = doc;
                    this.page = new PDPage(PDRectangle.A4);
                    this.doc.addPage(this.page);
                    this.stream = new PDPageContentStream(this.doc, this.page);
                    this.cursor = new Cursor(this.page.getMediaBox().getHeight() - MARGEM);
                }

                void close() throws IOException {
                    if (this.stream != null) {
                        this.stream.close();
                        this.stream = null;
                    }
                }

                private void novaPagina() throws IOException {
                    close();
                    this.page = new PDPage(PDRectangle.A4);
                    this.doc.addPage(this.page);
                    this.stream = new PDPageContentStream(this.doc, this.page);
                    this.cursor = new Cursor(this.page.getMediaBox().getHeight() - MARGEM);
                }

                float larguraUtil(float tamanhoFonte) {
                    return this.page.getMediaBox().getWidth() - 2 * MARGEM;
                }

                void escreverComWrap(PDFont fonte, float tamanho, String texto) throws IOException {
                    String s = sanitizar(texto);
                    float larguraPagina = larguraUtil(tamanho);

                    String[] palavras = s.split(" ");
                    StringBuilder linha = new StringBuilder();

                    for (int i = 0; i < palavras.length; i++) {
                        String palavra = palavras[i];
                        String tentativa = linha.length() == 0 ? palavra : linha + " " + palavra;
                        float largura = (fonte.getStringWidth(tentativa) / 1000f) * tamanho;
                        if (largura <= larguraPagina) {
                            if (linha.length() == 0) {
                                linha.append(palavra);
                            } else {
                                linha.append(' ').append(palavra);
                            }
                        } else {
                            // escreve a linha atual
                            garantirEspacoEEscreverLinha(fonte, tamanho, linha.toString());
                            linha.setLength(0);
                            linha.append(palavra);
                        }
                    }

                    if (linha.length() > 0) {
                        garantirEspacoEEscreverLinha(fonte, tamanho, linha.toString());
                    }
                }

                private void garantirEspacoEEscreverLinha(PDFont fonte, float tamanho, String linhaTexto) throws IOException {
                    if (this.cursor.y < MARGEM + ALTURA_LINHA) {
                        novaPagina();
                    }
                    this.stream.beginText();
                    this.stream.setFont(fonte, tamanho);
                    this.stream.newLineAtOffset(MARGEM, this.cursor.y);
                    this.stream.showText(linhaTexto);
                    this.stream.endText();
                    this.cursor.pular(ALTURA_LINHA);
                }
            }

            PageWriter writer = new PageWriter(documento);
            try {
                writer.escreverComWrap(fonteNegrito, 18, "Cronograma de Serviços");
                writer.escreverComWrap(fonteNormal, 11, "Usuario: " + usuario.getNome());
                writer.escreverComWrap(fonteNormal, 11, "Periodo: " + rotuloPeriodo(periodo, dataInicio, dataFim));
                writer.escreverComWrap(fonteNormal, 11, "Total de atividades: " + atividadesOrdenadas.size());
                writer.cursor.pular(ALTURA_LINHA);

                if (atividadesOrdenadas.isEmpty()) {
                    writer.escreverComWrap(fonteNormal, 12, "Nenhuma atividade encontrada para este periodo.");
                } else {
                    int indice = 1;
                    for (Atividade atividade : atividadesOrdenadas) {
                        writer.escreverComWrap(fonteNegrito, 12, indice + ". " + atividade.getCliente());
                        writer.escreverComWrap(fonteNormal, 10, "Endereco: " + (atividade.getEndereco() == null ? "" : atividade.getEndereco()));
                        writer.escreverComWrap(fonteNormal, 10,
                                "Data: " + atividade.getData().format(DATA_FORMATTER) + "  Hora: "
                                        + atividade.getHora().format(HORA_FORMATTER));
                        writer.escreverComWrap(fonteNormal, 10, "Valor: " + formatarMoeda(atividade.getValor()));
                        if (atividade.getDescricao() != null && !atividade.getDescricao().isBlank()) {
                            writer.escreverComWrap(fonteNormal, 10, "Descricao: " + atividade.getDescricao());
                        }
                        writer.cursor.pular(ALTURA_LINHA / 2);
                        indice++;
                    }
                }
            } finally {
                writer.close();
            }

            documento.save(output);
            return output.toByteArray();
        }
    }

    private void escreverLinha(PDPageContentStream conteudo, PDFont fonte, float tamanho, String texto, Cursor cursor)
            throws IOException {
        conteudo.beginText();
        conteudo.setFont(fonte, tamanho);
        conteudo.newLineAtOffset(MARGEM, cursor.y);
        conteudo.showText(sanitizar(texto));
        conteudo.endText();
        cursor.pular(ALTURA_LINHA);
    }

    private String rotuloPeriodo(PeriodoFiltro periodo, LocalDate dataInicio, LocalDate dataFim) {
        return switch (periodo) {
            case HOJE -> "Hoje - " + dataInicio.format(DATA_FORMATTER);
            case SEMANA -> "Semana " + dataInicio.format(DATA_CURTA_FORMATTER) + " a " + dataFim.format(DATA_CURTA_FORMATTER);
            case MES -> dataInicio.format(MES_FORMATTER);
            case TODOS -> "Todos";
        };
    }

    private String formatarMoeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    private String limitar(String texto, int tamanhoMaximo) {
        if (texto.length() <= tamanhoMaximo) {
            return texto;
        }
        return texto.substring(0, tamanhoMaximo - 3) + "...";
    }

    private String sanitizar(String texto) {
        return texto
                .replace('\u00A0', ' ')
                .replace("á", "a").replace("à", "a").replace("ã", "a").replace("â", "a")
                .replace("é", "e").replace("ê", "e")
                .replace("í", "i")
                .replace("ó", "o").replace("õ", "o").replace("ô", "o")
                .replace("ú", "u")
                .replace("ç", "c")
                .replace("Á", "A").replace("À", "A").replace("Ã", "A").replace("Â", "A")
                .replace("É", "E").replace("Ê", "E")
                .replace("Í", "I")
                .replace("Ó", "O").replace("Õ", "O").replace("Ô", "O")
                .replace("Ú", "U")
                .replace("Ç", "C");
    }

    private static class Cursor {
        private float y;

        Cursor(float y) {
            this.y = y;
        }

        void pular(float valor) {
            y -= valor;
        }
    }
}
