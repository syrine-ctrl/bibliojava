package api;

import java.util.List;

public class OpenLibraryResponse {
    private int numFound;
    private List<LivreAPIResult> docs;

    public int getNumFound() { return numFound; }
    public void setNumFound(int numFound) { this.numFound = numFound; }

    public List<LivreAPIResult> getDocs() { return docs; }
    public void setDocs(List<LivreAPIResult> docs) { this.docs = docs; }
}
