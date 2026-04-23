package api;

import java.util.List;

public class LivreAPIResult {
    private String title;
    private List<String> author_name;
    private Integer first_publish_year;
    private List<String> isbn;
    private Integer cover_i;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getAuthor_name() { return author_name; }
    public void setAuthor_name(List<String> author_name) { this.author_name = author_name; }

    public Integer getFirst_publish_year() { return first_publish_year; }
    public void setFirst_publish_year(Integer first_publish_year) { this.first_publish_year = first_publish_year; }

    public List<String> getIsbn() { return isbn; }
    public void setIsbn(List<String> isbn) { this.isbn = isbn; }

    public Integer getCover_i() { return cover_i; }
    public void setCover_i(Integer cover_i) { this.cover_i = cover_i; }
    
    public String getFirstAuthor() {
        if (author_name != null && !author_name.isEmpty()) {
            return author_name.get(0);
        }
        return "Auteur inconnu";
    }
    
    public String getFirstIsbn() {
        if (isbn != null && !isbn.isEmpty()) {
            return isbn.get(0);
        }
        return "";
    }
    
    public String getCoverUrl() {
        if (cover_i != null) {
            return "https://covers.openlibrary.org/b/id/" + cover_i + "-M.jpg";
        }
        return "";
    }

    @Override
    public String toString() {
        return title + " (" + getFirstAuthor() + ")";
    }
}
