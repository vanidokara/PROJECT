import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;
public class WeatherApp extends Application {
    private static final String API_KEY = "YOUR_API_KEY";
    @Override
    public void start(Stage stage) {
        Label title = new Label(" Weather Forecast");
        title.setFont(new Font("Arial", 26));
        TextField cityField = new TextField();
        cityField.setPromptText("Enter city name");
        cityField.setMaxWidth(200);
        Button searchBtn = new Button("Check Weather");
        Label tempLabel = new Label("Temperature: --");
        Label humidityLabel = new Label("Humidity: --");
        Label conditionLabel = new Label("Condition: --");
        tempLabel.setStyle("-fx-font-size:16;");
        humidityLabel.setStyle("-fx-font-size:16;");
        conditionLabel.setStyle("-fx-font-size:16;");
        Label status = new Label("");
        searchBtn.setOnAction(e -> {
            String city = cityField.getText();
            if(city.isEmpty()){
                status.setText("Please enter a city name.");
                return;
            }
            try{
                String urlString =
                        "https://api.openweathermap.org/data/2.5/weather?q="
                                + city + "&appid=" + API_KEY + "&units=metric";
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while((line = reader.readLine()) != null){
                    response.append(line);
                }
                reader.close();
                JSONObject obj = new JSONObject(response.toString());
                double temp = obj.getJSONObject("main").getDouble("temp");
                int humidity = obj.getJSONObject("main").getInt("humidity");
                String condition = obj.getJSONArray("weather")
                        .getJSONObject(0)
                        .getString("description");
                tempLabel.setText(" Temperature: " + temp + " °C");
                humidityLabel.setText(" Humidity: " + humidity + "%");
                conditionLabel.setText("Condition: " + condition);
                status.setText("Weather updated successfully");
            }
            catch(Exception ex){
                status.setText(" Could not fetch weather data");
            }
        });
        VBox weatherBox = new VBox(10, tempLabel, humidityLabel, conditionLabel);
        weatherBox.setAlignment(Pos.CENTER);
        VBox root = new VBox(20,
                title,
                cityField,
                searchBtn,
                weatherBox,
                status
        );
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom,#87CEEB,#ffffff);"
        );
        searchBtn.setStyle(
                "-fx-background-color:#0077ff;" +
                "-fx-text-fill:white;" +
                "-fx-font-size:14;" +
                "-fx-padding:8 16 8 16;"
        );
        Scene scene = new Scene(root, 380, 350);
        stage.setTitle("Weather Forecast App");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch();
    }
}