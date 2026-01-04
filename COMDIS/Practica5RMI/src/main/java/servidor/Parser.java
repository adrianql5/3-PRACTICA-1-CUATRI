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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Parser {

    private static final String URL =
            "https://www.bolsasymercados.es/bme-exchange/es/Mercados-y-Cotizaciones/Acciones/Mercado-Continuo/Precios/ibex-35-ES0SI0000005";

    private final WebDriver driver;

    public Parser() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.setBinary("/usr/bin/chromium");
        options.addArguments(
                "--headless",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080"
        );

        this.driver = new ChromeDriver(options);
    }

    /**
     * Obtiene la lista de cotizaciones.
     * Mantiene un contador de símbolos para renombrar duplicados (símbolo + número).
     */
    public ArrayList<Cotizacion> obtenerCotizaciones() {
        driver.get(URL);

        // Espera hasta que haya al menos una fila en la tabla (o hasta timeout)
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr")));

        List<WebElement> filas = driver.findElements(By.cssSelector("table tbody tr"));
        ArrayList<Cotizacion> resultado = new ArrayList<>();

        // Mapa para llevar cuenta de apariciones de cada símbolo base
        Map<String, Integer> contadorSimbolos = new HashMap<>();

        for (WebElement fila : filas) {
            List<WebElement> celdas = fila.findElements(By.tagName("td"));
            if (celdas.size() < 3) continue; // seguridad mínima

            String nombre = safeText(celdas.get(0));
            if (nombre.isEmpty()) continue;

            double precio = parseNumber(celdas.get(1).getText());
            double variacion = parseNumber(celdas.get(2).getText());

            // Extraer símbolo base a partir del nombre (paréntesis o primeras letras)
            String simboloBase = extraerSimbolo(nombre);

            // Asegurar unicidad: si ya existe, añadir sufijo numérico incrementado
            String simboloFinal;
            if (contadorSimbolos.containsKey(simboloBase)) {
                int nuevo = contadorSimbolos.get(simboloBase) + 1;
                contadorSimbolos.put(simboloBase, nuevo);
                simboloFinal = simboloBase + nuevo; // p.ej. IBE2
            } else {
                contadorSimbolos.put(simboloBase, 1);
                simboloFinal = simboloBase;
            }

            // Solo añadir si precio válido (>0)
            if (precio > 0) {
                resultado.add(new Cotizacion(simboloFinal, nombre, precio, variacion));
            }
        }

        return resultado;
    }

    /**
     * Intenta obtener texto del elemento; si getText() no da nada, usa textContent.
     */
    private String safeText(WebElement el) {
        try {
            String t = el.getText();
            if (t != null && !t.trim().isEmpty()) return t.trim();
            String attr = el.getAttribute("textContent");
            return attr == null ? "" : attr.trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Convierte strings en formato europeo a double.
     * Maneja: "169,1000" -> 169.1   y   "-2,87%" -> -2.87
     */
    private double parseNumber(String texto) {
        if (texto == null) return 0.0;
        texto = texto.trim();

        // Quitar símbolos comunes
        texto = texto.replace("€", "")
                .replace("%", "")
                .replace(" ", "")
                .trim();

        if (texto.isEmpty() || texto.equals("-") || texto.equals("--")) return 0.0;

        // Si tiene puntos y comas (1.234,56) => quitar puntos (miles) y convertir coma a punto
        if (texto.contains(".") && texto.contains(",")) {
            texto = texto.replace(".", "").replace(",", ".");
        } else if (texto.contains(",")) {
            // Solo coma => formato europeo decimal
            texto = texto.replace(",", ".");
        }
        // Si solo tiene punto, asumimos formato inglés y no tocamos.

        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Extrae un símbolo base a partir del nombre.
     * - Si existe un texto entre paréntesis, lo usa (p.ej. "Empresa (SYM)" -> "SYM")
     * - Si no, usa la primera palabra (hasta 4 caracteres), en mayúsculas, limpiando no alfanuméricos.
     */
    private String extraerSimbolo(String nombre) {
        if (nombre == null || nombre.isEmpty()) return "";

        // Buscar paréntesis primero
        int p1 = nombre.indexOf('(');
        int p2 = nombre.indexOf(')');
        if (p1 >= 0 && p2 > p1) {
            String entre = nombre.substring(p1 + 1, p2).trim();
            if (!entre.isEmpty()) {
                return sanitizeSymbol(entre).toUpperCase();
            }
        }

        // Si no hay paréntesis, usar la primera palabra
        String[] partes = nombre.split("\\s+");
        if (partes.length > 0) {
            String primera = partes[0].toUpperCase();
            primera = sanitizeSymbol(primera);
            return primera.substring(0, Math.min(4, primera.length()));
        }

        // Fallback: primeros 4 caracteres del nombre
        String s = sanitizeSymbol(nombre).toUpperCase();
        return s.substring(0, Math.min(4, s.length()));
    }

    /**
     * Elimina caracteres no alfanuméricos del símbolo (guiones, puntos, etc.)
     */
    private String sanitizeSymbol(String s) {
        return s.replaceAll("[^A-Za-z0-9]", "");
    }

    public void cerrar() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }
}
