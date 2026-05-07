package com.leads.application.usecase;

import com.leads.application.dto.LeadDto;
import com.leads.domain.exception.CsvInvalidoException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class CsvParserService {

    private static final Set<String> REQUIRED_COLUMNS = Set.of(
            "nome", "email", "telefone", "origem", "data_cadastro"
    );

    private static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy")
    );

    private static final List<DateTimeFormatter> DATETIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    );

    public List<LeadDto> parse(MultipartFile file) {
        validateFileNotEmpty(file);
        return readAndParseLines(file);
    }

    private void validateFileNotEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CsvInvalidoException("Arquivo CSV está vazio ou não foi enviado.");
        }
    }

    private List<LeadDto> readAndParseLines(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            // Strip UTF-8 BOM if present (common in Excel-exported CSVs)
            if (headerLine != null && headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }

            String separator = detectSeparator(headerLine);
            Map<String, Integer> columnIndex = validateAndMapHeader(headerLine, separator);

            return parseDataLines(reader, columnIndex, separator);
        } catch (CsvInvalidoException e) {
            throw e;
        } catch (Exception e) {
            throw new CsvInvalidoException("Erro ao ler o arquivo CSV: " + e.getMessage());
        }
    }

    /**
     * Auto-detect the CSV separator by checking which common delimiter
     * produces the most columns from the header line.
     */
    private String detectSeparator(String headerLine) {
        if (headerLine == null || headerLine.isBlank()) {
            return ",";
        }
        String[] candidates = {",", ";", "\t", "|"};
        String best = ",";
        int maxCols = 0;
        for (String sep : candidates) {
            int count = headerLine.split(sep.equals("|") ? "\\|" : sep, -1).length;
            if (count > maxCols) {
                maxCols = count;
                best = sep;
            }
        }
        return best;
    }

    /**
     * Validates that all required columns are present and returns a map
     * of column name -> index so columns can be in any order.
     */
    private Map<String, Integer> validateAndMapHeader(String headerLine, String separator) {
        if (headerLine == null || headerLine.isBlank()) {
            throw new CsvInvalidoException("Arquivo CSV não possui cabeçalho.");
        }

        String regex = separator.equals("|") ? "\\|" : separator;
        String[] rawColumns = headerLine.split(regex, -1);
        List<String> columns = Arrays.stream(rawColumns)
                .map(String::trim)
                .map(String::toLowerCase)
                // Remove surrounding quotes if present
                .map(c -> c.replaceAll("^\"|\"$", ""))
                .toList();

        Map<String, Integer> indexMap = new HashMap<>();
        for (int i = 0; i < columns.size(); i++) {
            indexMap.put(columns.get(i), i);
        }

        Set<String> missing = new HashSet<>();
        for (String required : REQUIRED_COLUMNS) {
            if (!indexMap.containsKey(required)) {
                missing.add(required);
            }
        }

        if (!missing.isEmpty()) {
            throw new CsvInvalidoException(
                    "Colunas obrigatórias ausentes: " + missing +
                    ". Encontradas: " + columns +
                    ". Separador detectado: '" + separator + "'"
            );
        }

        return indexMap;
    }

    private List<LeadDto> parseDataLines(BufferedReader reader,
                                          Map<String, Integer> columnIndex,
                                          String separator) throws Exception {
        List<LeadDto> leads = new ArrayList<>();
        String line;
        int lineNumber = 1;

        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }
            LeadDto dto = parseLine(line, lineNumber, columnIndex, separator);
            leads.add(dto);
        }

        return leads;
    }

    private LeadDto parseLine(String line, int lineNumber,
                               Map<String, Integer> columnIndex,
                               String separator) {
        String regex = separator.equals("|") ? "\\|" : separator;
        String[] values = line.split(regex, -1);

        int maxIndex = Collections.max(columnIndex.values());
        if (values.length <= maxIndex) {
            throw new CsvInvalidoException(
                    "Linha " + lineNumber + " possui menos colunas que o esperado (" +
                    values.length + " encontradas, mínimo " + (maxIndex + 1) + " necessárias)."
            );
        }

        String nome = getValueAt(values, columnIndex.get("nome"));
        String email = getValueAt(values, columnIndex.get("email"));
        String telefone = getValueAt(values, columnIndex.get("telefone"));
        String origem = getValueAt(values, columnIndex.get("origem"));
        LocalDate dataCadastro = parseDate(
                getValueAt(values, columnIndex.get("data_cadastro")), lineNumber);

        return new LeadDto(nome, email, telefone, origem, dataCadastro, lineNumber);
    }

    private String getValueAt(String[] values, int index) {
        String val = values[index].trim();
        // Remove surrounding quotes
        if (val.length() >= 2 && val.startsWith("\"") && val.endsWith("\"")) {
            val = val.substring(1, val.length() - 1);
        }
        return val;
    }

    private LocalDate parseDate(String dateStr, int lineNumber) {
        if (dateStr.isBlank()) {
            return null;
        }
        // Try date-only formats first
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException ignored) {
                // Try next format
            }
        }
        // Try datetime formats and extract just the date part
        for (DateTimeFormatter formatter : DATETIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(dateStr, formatter).toLocalDate();
            } catch (DateTimeParseException ignored) {
                // Try next format
            }
        }
        throw new CsvInvalidoException(
                "Data inválida na linha " + lineNumber + ": " + dateStr +
                ". Formatos aceitos: yyyy-MM-dd, dd/MM/yyyy, dd/MM/yyyy HH:mm:ss, etc."
        );
    }
}
