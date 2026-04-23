import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;

public class CsvValidator {

    //Codigos de seguro permtiidos segun SaludVital
    private static final Set<String> VALID_INSURANCE_CODES = Set.of("IESS", "PRIVADO", "NINGUNO");
    //Formato de fecha requerido por el sistema de facturación
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    //Encabezado esperado emitido por el sistema de admisiones
    private static final String EXPECTED_HEADER = "patient_id,full_name,appointment_date,insurance_code";

    
    // Invoacion para ApaacheCamel para decidir si el archivo sera valido o no 
    public boolean isValid(String body) {
        // Verificamos si el archivo esta vacio
        if (body == null || body.trim().isEmpty()) {
            System.out.println("Archivo vacio");
            return false;
        }

        //Normalizcaion de saltos de linea 
        String[] lines = body.trim().replaceAll("\r\n", "\n").replaceAll("\r", "\n").split("\n");

        //Validacion de encabezado
        String header = lines[0].trim().toLowerCase();
        if (!header.equals(EXPECTED_HEADER)) {
            System.out.println("Columnas invalidas: " + lines[0]);
            return false;
        }

        //Validacion de que el archivo tenga al menos una fila de datos
        if (lines.length < 2) {
            System.out.println("El archivo no tiene filas de datos");
            return false;
        }

        // Validar contenido de cada fila de datos
        // i = 1 saltamos encabezado
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty())
                continue;

            String[] fields = line.split(",", -1);

            if (fields.length != 4) {
                System.out.println("Fila " + i + ": se esperaban 4 campos, se encontraron " + fields.length);
                return false;
            }

            //Ningun campo vacio, Facturacion requiere datos completos
            for (int j = 0; j < fields.length; j++) {
                if (fields[j].trim().isEmpty()) {
                    System.out.println("Fila " + i + ": campo " + j + " esta vacio");
                    return false;
                }
            }

            //Validacion de fecha con formato y que sea real
            String dateStr = fields[2].trim();
            if (!isValidDate(dateStr)) {
                System.out.println("Fila " + i + ": fecha invalida: " + dateStr);
                return false;
            }

            //Validacion de codigo de seguro
            String insurance = fields[3].trim().toUpperCase();
            if (!VALID_INSURANCE_CODES.contains(insurance)) {
                System.out.println("Fila " + i + ": seguro invalido: " + insurance);
                return false;
            }
        }

        return true;
    }

    private boolean isValidDate(String dateStr) {
        //Validacion formato
        if (!dateStr.matches("\\d{4}-\\d{2}-\\d{2}"))
            return false;
        //Validacion de fecha real con local date
        try {
            LocalDate.parse(dateStr, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

}
