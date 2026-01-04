// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package servidor;

import comun.Cotizacion;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    // URL de la web
    private static final String URL =
            "https://www.bolsasymercados.es/bme-exchange/es/Mercados-y-Cotizaciones/Acciones/Mercado-Continuo/Precios/ibex-35-ES0SI0000005";

    // Objeto que controla el navegador Chrome
    private final WebDriver driver;

    // Constructor que inicia Chrome en modo automático
    public Parser() {
        // Descarga la versión correcta de chromedriver, programa que permite controlar Chrome
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.setBinary("/usr/bin/chromium");
        options.addArguments(
                "--headless", // Modo sin interfaz gráfica, en segundo plano
                "--no-sandbox", // Recomendado para linux
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080"
        );

        // Lnazo chorme invisible y listo para visitar webs
        this.driver = new ChromeDriver(options);
    }

    // Método que obtiene las cotizaciones de la web
    public ArrayList<Cotizacion> obtenerCotizaciones() {
        // Esto hace que el chome oculto abra la página web
        driver.get(URL);

        // Esperar a que haya filas de tabla reales, por si la página tarda en cargar la tabla con JavaScript
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("table tbody tr")));

        // Obtener todas las filas de la tabla de cotizaciones
        List<WebElement> filas = driver.findElements(By.cssSelector("table tbody tr"));

        ArrayList<Cotizacion> lista = new ArrayList<>();

        for (WebElement fila : filas) {
            List<WebElement> c = fila.findElements(By.tagName("td"));

            // Si tenemos menos de 3 columnas, no es una fila válida
            if (c.size() < 3) continue;

            // Leo el nombre que es la primera columna
            String nombre = c.get(0).getText().trim();
            if (nombre.isEmpty()) continue;

            // Leo el precio que es la segunda columna
            double precio = parseNumber(c.get(1).getText());

            // Leo la variación que es la tercera columna
            String variacion = c.get(2).getText().trim();

            // Creo la cotización y la añado a la lista
            lista.add(new Cotizacion(nombre, precio, variacion));
        }

        return lista;
    }

    // Método auxiliar para convertir un texto en un número decimal
    private double parseNumber(String texto) {
        if (texto == null) return 0.0;

        texto = texto.replace("€", "")
                .replace("%", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(",", ".")
                .trim();

        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Método para cerrar el navegador y liberar recursos
    public void cerrar() {
        if (driver != null) driver.quit();
    }
}
