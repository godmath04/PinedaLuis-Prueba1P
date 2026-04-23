import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

public class FileTransferRoute extends RouteBuilder {
    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.configure().addRoutesBuilder(new FileTransferRoute());
        main.run();
    }

    @Override
    public void configure() throws Exception {
        
        //Ruta base de la carpeta data
        String basePath = "/home/luisp/Documents/IntegracionSistemas/PinedaLuis-Prueba1P/data";

        //Endpoint de entrada, delete=true evita el reprocesado
        from("file:" + basePath + "/input?delete=true")
                //Filtra que solo procese archivos .csv
                .filter(header("CamelFileName").endsWith(".csv"))
                .log("Archivo detectado: ${file:name}")
                .convertBodyTo(String.class)
                //Validacion condicional
                .choice()
                .when(method(new CsvValidator(), "isValid"))
                .log("Archivo valido  ${file:name} + moviendo a output")
                .to("file:" + basePath + "/output")
                .setHeader("CamelFileName", simple("${file:name.noext}_${date:now:yyyy-MM-dd_HHmmss}.csv"))
                .to("file:" + basePath + "/archive")
                .log("Archivado como: ${header.CamelFileName}")
                .otherwise()
                .log("Archivo invalido ${file:name}  + moviendo a error ")
                .to("file:" + basePath + "/error")
                .end();
    }
}
