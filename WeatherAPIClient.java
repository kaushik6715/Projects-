import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import org.json.JSONObject;

/*
 * ================================================================
 *  CODTECH INTERNSHIP PROJECT - REST API CLIENT
 *  Demonstrates:
 *      ✔ HTTP GET request using Java HttpClient
 *      ✔ Consuming a public REST API
 *      ✔ Parsing JSON data
 *      ✔ Printing structured weather information
 * ================================================================
 */

public class WeatherAPIClient {

    // PUBLIC API (No API Key Needed)
    // Open-Meteo Free Weather API
    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast?"
            + "latitude=13.0827&longitude=80.2707&current_weather=true"; 
            // Chennai coordinates

    public static void main(String[] args) {

        try {
            System.out.println("Fetching weather data from API...\n");

            // Create HTTP Client
            HttpClient client = HttpClient.newHttpClient();

            // Create HTTP GET Request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .GET()
                    .build();

            // Send the request
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            // Print the raw JSON (optional)
            // System.out.println(response.body());

            // Parse JSON response
            JSONObject json = new JSONObject(response.body());
            JSONObject currentWeather = json.getJSONObject("current_weather");

            // Extract fields
            double temperature = currentWeather.getDouble("temperature");
            double windSpeed = currentWeather.getDouble("windspeed");
            String time = currentWeather.getString("time");

            // Structured Output
            System.out.println("=== Current Weather Data (Chennai) ===");
            System.out.println("Temperature   : " + temperature + " °C");
            System.out.println("Wind Speed    : " + windSpeed + " km/h");
            System.out.println("Observation Time: " + time);
            System.out.println("======================================");

        } catch (Exception e) {
            System.out.println("Error fetching data: " + e.getMessage());
        }
    }
}
