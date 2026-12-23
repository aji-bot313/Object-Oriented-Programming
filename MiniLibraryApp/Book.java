public class Book {
    private int id;
    private String title;
    private String author;
    private int publishYear;
    private String category;
    private String status;

    public Book() {}

    public Book(int id, String title, String author, int publishYear, String category, String status) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publishYear = publishYear;
        this.category = category;
        this.status = status;
    }

    public Book(String title, String author, int publishYear, String category, String status) {
        this.title = title;
        this.author = author;
        this.publishYear = publishYear;
        this.category = category;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getPublishYear() { return publishYear; }
    public void setPublishYear(int publishYear) { this.publishYear = publishYear; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
