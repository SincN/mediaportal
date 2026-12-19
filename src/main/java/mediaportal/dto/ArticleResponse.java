package mediaportal.dto;

import mediaportal.entity.Article;

import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String content, String author, LocalDate publicationDate) {

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(article.getId(), article.getTitle(), article.getContent(),
                article.getAuthor(), article.getPublicationDate());
    }
}
