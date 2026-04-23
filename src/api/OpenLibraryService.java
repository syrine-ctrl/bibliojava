package api;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class OpenLibraryService {
    private static final String BASE_URL = "https://openlibrary.org/search.json?title=";
    private Gson gson;

    public OpenLibraryService() {
        gson = new Gson();
    }

    public List<LivreAPIResult> rechercher(String titre) {
        List<LivreAPIResult> results = new ArrayList<>();
        try {
            String encodedTitle = URLEncoder.encode(titre, "UTF-8");
            URL url = new URL(BASE_URL + encodedTitle);
            
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                System.out.println("Failed : HTTP error code : " + conn.getResponseCode());
                return results;
            }

            InputStreamReader reader = new InputStreamReader(conn.getInputStream(), "UTF-8");
            OpenLibraryResponse response = gson.fromJson(reader, OpenLibraryResponse.class);
            reader.close();
            
            if (response != null && response.getDocs() != null) {
                results = response.getDocs();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }
}
