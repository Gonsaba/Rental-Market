import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class App {
	public static void main(String[] args) throws SQLException, IOException {
        
        try{
            for(int i = 1; i < 100; i++){ //Todos recogidos hasta la página 99 inclusive (1484 prods)
                //1. ENTRA A LA CATEGORÍA 
                // Conectarse a la página web y obtener el documento HTML
                Document document = Jsoup.connect("https://ahorramercado.com/comparador/"+i).get();   
            
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }     
                
                //2. ENCUENTRA ITEM CON TODOS LOS PRODUCTOS                
                // Encontrar el elemento que contiene todos los productos
                Element comparadorDiv = document.getElementById("scrollinfinitecomparador");

                //3. ENCUENTRA TODOS LOS ELEMENTOS "a" DE TODOS LOS PRODUCTOS    
                // Encontrar todos los elementos "a" dentro del elemento "div" con clase "card item"
                Elements anchorElements = comparadorDiv.select("div.card.item > a");

                //Lista para almacenar las URLs de los productos
                List<String> urlsProductos = new ArrayList<>();
    
                //4. ITERA SOBRE CADA ELEMENTO "a" Y EXTRAE LA URL DEL ATRIBUTO "href"
                for (Element anchorElement : anchorElements) {
                    String urlProducto = anchorElement.attr("href");
                    urlsProductos.add(urlProducto);
                }
    
                //Imprime las URLs de los productos
                for (String url : urlsProductos) {
                    System.out.println(url);
                }
    
                parseaProductos(urlsProductos);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
	}

    public static void parseaProductos(List<String> urlsProductos){
        Map<String, Double> mapa = new HashMap<String, Double>(); //supermercado-precio
        
        for (String URL : urlsProductos) {
            try {
                // Entrar al enlace de cada producto
                Document document = Jsoup.connect("https://ahorramercado.com/" + URL).get();
            
                // Encuentra todos los elementos dentro de <div class="item-detailed">
                Elements itemDetailedElements = document.select("div.item-detailed");

                // Asegurar de que haya al menos un elemento
                if (!itemDetailedElements.isEmpty()) {
                    // Obtener el primer elemento
                    Element itemDetailed = itemDetailedElements.first();

                    // Obtener información del primer elemento <div class="card item">
                    Element cardItem = itemDetailed.select("div.card.item").first();
                    String nombreProducto = cardItem.select("span.info-top strong").first().text();
                    String marcaProducto = cardItem.select("span.brand").first().text();

                    // Descomponer el nombre del producto
                    ProductDetails productDetails = extractProductDetails(nombreProducto);

                    // Imprimir los datos descompuestos del primer elemento
                    System.out.println("Nombre del producto: " + productDetails.getNombreSimplificado());
                    System.out.println("Marca del producto: " + marcaProducto);
                    System.out.println("Detalles: " + productDetails.getDetalles());
                    System.out.println("Cantidad: " + productDetails.getCantidad());
                    System.out.println("Unidad de medida: " + productDetails.getUnidadMedida());

                    // Capturar datos del segundo elemento <div class="card p-4 pricerows">
                    Element priceRows = itemDetailed.select("div.card.p-4.pricerows").first();
                    Elements priceElements = priceRows.select("div.pricerow");

                    for (Element priceElement : priceElements) {
                        // Obtener el nombre del supermercado desde el atributo "src" de la imagen
                        String imageUrl = priceElement.select("div.logo img").attr("src");
                        String supermercado = extractSupermarketName(imageUrl);

                        String precioText = priceElement.select("div.price span").text();
                        
                        // Remover el símbolo de euro y cualquier espacio en blanco adicional
                        String cleanPrecioText = precioText.replaceAll("[^\\d,]", "").replace(",", ".");

                        // Convertir el precio a tipo double
                        double precio = Double.parseDouble(cleanPrecioText);

                        mapa.put(supermercado, precio);

                        // Imprimir los datos de cada supermercado y precio
                        System.out.println("Supermercado: " + supermercado);
                        System.out.println("Precio: " + precio);
                    }
                    System.out.println("\n");

                    try {
                        DataInserter.insertData(productDetails.getNombreSimplificado(),
                                                marcaProducto, 
                                                productDetails.getCantidad(), 
                                                productDetails.getUnidadMedida(), 
                                                productDetails.getDetalles(), 
                                                mapa);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                } else {
                    System.out.println("No se encontró el elemento item-detailed");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

	private static String extractSupermarketName(String imageUrl) {
        // Utilizar expresiones regulares para extraer el nombre del supermercado
        Pattern pattern = Pattern.compile("/logo-(.*?).webp");
        Matcher matcher = pattern.matcher(imageUrl);

        if (matcher.find()) {
            return matcher.group(1);
        } else {
            return "Supermercado Desconocido";
        }
    }
					
	private static ProductDetails extractProductDetails(String productName) {
        // Inicializar las partes del nombre del producto
        String detalles = "";
        String cantidadText = "";
        String unidadMedida = "";
        String nombreSimplificado = productName;

        // Definir patrones de expresiones regulares
        Pattern detallesPattern = Pattern.compile("(sin gluten|sin lactosa|sin azúcar añadido|azucarado|pack x \\d+ unidades|pack \\d+ unidades|\\d+ x |pack de \\d+ unidades|\\d+ ud|sin Grasa|sin cafeína|sin gas)", Pattern.CASE_INSENSITIVE);
        Pattern cantidadPattern = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(\\S+)?$");
        //Pattern unidadMedidaPattern = Pattern.compile("([a-zA-Z]+)");

        // Buscar detalles en el nombre del producto
        Matcher detallesMatcher = detallesPattern.matcher(productName);
        while (detallesMatcher.find()) {
            detalles += detallesMatcher.group(1) + ", ";
        }

        // Buscar cantidad y unidad de medida en el nombre del producto
        Matcher cantidadMatcher = cantidadPattern.matcher(productName);
        if (cantidadMatcher.find()) {
            cantidadText = cantidadMatcher.group(1);
            unidadMedida = cantidadMatcher.group(2);
        }

        // Eliminar las partes encontradas del nombre simplificado
        for (String parteEncontrada : detalles.split(", ")) {
            nombreSimplificado = nombreSimplificado.replace(parteEncontrada, "");
        }
        nombreSimplificado = nombreSimplificado.trim();

        // Eliminar la última coma de detalles si existe
        detalles = detalles.replaceAll(",$", "");

        // Convertir el precio a tipo double
        double cantidad;
        if(cantidadText == null || cantidadText.isEmpty()){
            cantidad = 0.0;
        }else{
            cantidad = Double.parseDouble(cantidadText);
        }

        return new ProductDetails(detalles, cantidad, unidadMedida, nombreSimplificado);
    }

    // Clase para almacenar los detalles del producto
    private static class ProductDetails {
        private final String detalles;
        private final double cantidad;
        private final String unidadMedida;
        private final String nombreSimplificado;

        public ProductDetails(String detalles, double cantidad, String unidadMedida, String nombreSimplificado) {
            this.detalles = detalles;
            this.cantidad = cantidad;
            this.unidadMedida = unidadMedida;
            this.nombreSimplificado = nombreSimplificado;
        }

        public String getDetalles() {
            return detalles;
        }

        public double getCantidad() {
            return cantidad;
        }

        public String getUnidadMedida() {
            return unidadMedida;
        }

        public String getNombreSimplificado() {
            return nombreSimplificado;
        }
    }
}

