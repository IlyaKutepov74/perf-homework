package com.example.perf_homework.dbcompare.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "product_reviews")
@CompoundIndex(name = "idx_mongo_review_product_created", def = "{'productId': 1, 'createdAt': 1}")
public class ReviewMongoDoc {

    @Id
    private String id;

    private String productId;
    private String author;
    private int rating;
    private String text;
    private LocalDateTime createdAt;

    public ReviewMongoDoc() {
    }

    public ReviewMongoDoc(String productId, String author, int rating, String text, LocalDateTime createdAt) {
        this.productId = productId;
        this.author = author;
        this.rating = rating;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}